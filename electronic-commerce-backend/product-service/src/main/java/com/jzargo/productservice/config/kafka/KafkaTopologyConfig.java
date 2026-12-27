package com.jzargo.productservice.config.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jzargo.core.StreamCustomHeaders;
import com.jzargo.core.command.createProductSaga.SagaProductCreationCommand;
import com.jzargo.core.command.createProductSaga.SagaProductCreationFinished;
import com.jzargo.productservice.entity.SagaStatus;
import com.jzargo.productservice.helper.DebeziumMessageParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.processor.api.FixedKeyProcessor;
import org.apache.kafka.streams.processor.api.FixedKeyProcessorContext;
import org.apache.kafka.streams.processor.api.FixedKeyRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JacksonJsonSerde;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
@Slf4j
@EnableKafkaStreams
@ConditionalOnBooleanProperty("kafka.streams.enabled")
public class KafkaTopologyConfig {

    private final KafkaPropertyStorage kafkaPropertyStorage;
    private final ObjectMapper objectMapper;

    @Autowired
    @SuppressWarnings("unchecked")
    public void sagaCreateProductKStream(StreamsBuilder builder) {

        String sagaEntitiesDebeziumTopicName =
                kafkaPropertyStorage.getTopics().getSagaEntitiesDebeziumTopicName();

        String sagaProductCreateTopicName =
                kafkaPropertyStorage.getTopics().getProductCreateSaga().getName();


        builder

                .stream(
                        sagaEntitiesDebeziumTopicName,
                        Consumed.with(
                                new Serdes.StringSerde(),
                                new Serdes.StringSerde()
                        )
                )

                .filter((key, value) -> value != null && !value.isBlank())

                .peek(
                        (key, value) -> log.info("Kafka streams started processing a message with key {}", key)
                )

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
                            var op = DebeziumMessageParser.getOperationByRoot(
                                    (Map<String, Object>) value
                            );

                            return op.equals("c") ||
                                    op.equals("u") ||
                                    op.equals("r");
                        }
                )



                .peek(
                        (key, value) ->
                                log.info(
                                        "Caught a message made by debezium with payload {}",
                                        value
                                )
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

                                var productId = record.value().getProductId();

                                String commandClass = record.value().getClass().getSimpleName();

                                String rawIdempotencyKey = String.join(":",
                                        String.valueOf(productId),
                                        commandClass
                                );

                                String idempotencyId = UUID.nameUUIDFromBytes(rawIdempotencyKey.getBytes(StandardCharsets.UTF_8)).toString();

                                record.headers()
                                        .add(
                                                StreamCustomHeaders.IDEMPOTENCY_KEY,
                                                idempotencyId.getBytes(StandardCharsets.UTF_8)
                                        )
                                        .add(
                                                StreamCustomHeaders.CLASSID_KEY,
                                                record.value().getClass().getName().getBytes()
                                        )
                                        .add(
                                                StreamCustomHeaders.SAGA_ID_KEY,
                                                String.valueOf(productId).getBytes()
                                        );

                                context.forward(record);
                            }

                        }
                )


                .to(sagaProductCreateTopicName,
                        Produced.with(
                                new Serdes.StringSerde(),
                                new JacksonJsonSerde<>()
                        )
                );
    }

    private KeyValue<String, SagaProductCreationCommand> convert (Map<String, Object> root) {

        var after = DebeziumMessageParser.getAfterByRoot(root);

        Number nid = (Number) after.get("id");

        long id = nid.longValue();

        SagaProductCreationCommand command;

        SagaStatus status = SagaStatus.valueOf(
                (String) after.get("status")
        );



        if (
                        status.equals( SagaStatus.PROCESSING)
        ) {

            command = DebeziumMessageParser.getSagaCreateCommandByAfter(after);

        } else if ( status.equals(SagaStatus.EXPIRED)) {

            command = DebeziumMessageParser.getCompensationCommand(after);

        } else {

            command = new SagaProductCreationFinished(id);

        }

        return KeyValue.pair(Long.toString(id), command);

    }
}
