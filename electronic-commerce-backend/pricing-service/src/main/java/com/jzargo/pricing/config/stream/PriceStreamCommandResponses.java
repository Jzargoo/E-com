package com.jzargo.pricing.config.stream;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jzargo.core.StreamCustomHeaders;
import com.jzargo.core.command.createProductSaga.PricingCommandResponse;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommandResponse;
import com.jzargo.core.command.createProductSaga.SagaProductCreationCommand;
import com.jzargo.core.helper.DebeziumParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.processor.api.FixedKeyProcessor;
import org.apache.kafka.streams.processor.api.FixedKeyProcessorContext;
import org.apache.kafka.streams.processor.api.FixedKeyRecord;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class PriceStreamCommandResponses {

    private final ObjectMapper objectMapper;

    @SuppressWarnings("unchecked")
    @Bean
    public Function<KStream<String, String>, KStream<String,SagaProductCreationCommand>> priceProductCreationCommandResponses(){
        return inputStream -> inputStream

                .filter((key, value) -> value != null && !value.isBlank())

                .peek((key, value) ->
                        log.info("Caught a message from Debezium"))

                .mapValues(
                        value -> {
                            try {
                                return objectMapper.readValue(
                                        value, Map.class
                                );
                            } catch (JsonProcessingException e) {
                                log.error(
                                        "The saga create product stream " +
                                                "caught an error related with json processing",e
                                );
                                throw new RuntimeException(e);
                            }
                        }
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
                                        .add(StreamCustomHeaders.IDEMPOTENCY_KEY, idempotencyId.getBytes(StandardCharsets.UTF_8));

                                context.forward(record);
                            }


                        }
                );
    }

    private KeyValue<String, SagaProductCreationCommand> convert(Map<String, Object> value) {

        if (
                DebeziumParser.getOperationByRoot(value).equalsIgnoreCase("d")
        ) {

            Number number = (Number) DebeziumParser.getBeforeByRoot(value).get("product_id");

            return new KeyValue<>(
                    number.toString(), new PricingCompensationCommandResponse(number.longValue(), "Pricing was compensated")
            );

        }  else {

            Number number = (Number) DebeziumParser.getAfterByRoot(value).get("product_id");

            return new KeyValue<>(
                    number.toString(), new PricingCommandResponse(number.longValue())
            );

        }

    }
}