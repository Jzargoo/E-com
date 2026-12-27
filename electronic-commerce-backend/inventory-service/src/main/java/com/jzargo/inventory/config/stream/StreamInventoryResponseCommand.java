package com.jzargo.inventory.config.stream;

import com.jzargo.core.StreamCustomHeaders;
import com.jzargo.core.command.createProductSaga.InventoryCommandResponse;
import com.jzargo.core.command.createProductSaga.InventoryCompensationCommandResponse;
import com.jzargo.core.command.createProductSaga.SagaProductCreationCommand;
import com.jzargo.core.helper.DebeziumParser;
import com.jzargo.inventory.GlobalLogger;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.processor.api.FixedKeyProcessor;
import org.apache.kafka.streams.processor.api.FixedKeyProcessorContext;
import org.apache.kafka.streams.processor.api.FixedKeyRecord;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Configuration
@RequiredArgsConstructor
public class StreamInventoryResponseCommand {

    private final ObjectMapper objectMapper;

    @SuppressWarnings("unchecked")
    @Bean
    public Function<
            KStream<String, String>,
            KStream<String, SagaProductCreationCommand>
            > processStreamInventoryResponseCommand() {

        return stream -> stream
                .filter((key, value) -> value != null && !value.isBlank())

                .peek((key, value) -> GlobalLogger.logCaughtMessage(key))

                .mapValues(
                        value -> objectMapper.readValue(value, Map.class)
                )

                .filter(
                        (key, value) -> {
                            var op = DebeziumParser.getOperationByRoot(
                                    (Map<String, Object>) value
                            );

                            return op.equals("c") ||
                                    op.equals("r") ||
                                    op.equals("d");
                        }
                )

                .map(
                        (key, value) -> convert(value)
                )

                .processValues(
                        () -> new FixedKeyProcessor<String, SagaProductCreationCommand, SagaProductCreationCommand>() {

                            private FixedKeyProcessorContext<String, SagaProductCreationCommand> context;

                            @Override
                            public void init(FixedKeyProcessorContext<String, SagaProductCreationCommand> context) {

                                FixedKeyProcessor.super.init(context);

                                this.context = context;

                            }

                            @Override
                            public void process(FixedKeyRecord<String, SagaProductCreationCommand> record) {

                                Long productId = record.value().getProductId();

                                String commandClass = record.value().getClass().getSimpleName();

                                String rawIdempotencyKey = String.join(":",
                                        String.valueOf(productId),
                                        commandClass
                                );

                                String idempotencyId = UUID.nameUUIDFromBytes(rawIdempotencyKey.getBytes(StandardCharsets.UTF_8)).toString();

                                record.headers()
                                        .add(StreamCustomHeaders.SAGA_ID_KEY, productId.toString().getBytes())
                                        .add(StreamCustomHeaders.CLASSID_KEY, record.value().getClass().getName().getBytes())
                                        .add(StreamCustomHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString().getBytes());

                                context.forward(record);
                            }
                        }
                );
    }

    public KeyValue<String, SagaProductCreationCommand> convert(Map<String, Object> value) {

        if ("d".equalsIgnoreCase(DebeziumParser.getOperationByRoot(value))) {
            Number npi = (Number) DebeziumParser.getBeforeByRoot(value).get("product_id");

            InventoryCompensationCommandResponse payload = new InventoryCompensationCommandResponse(npi.longValue(), "");

            return new KeyValue<>(npi.toString(), payload);
        } else {
            Number npi = (Number) DebeziumParser.getAfterByRoot(value).get("product_id");

            InventoryCommandResponse payload = new InventoryCommandResponse(npi.longValue());

            return new KeyValue<>(npi.toString(), payload);
        }
    }
}
