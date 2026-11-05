package com.jzargo.pricing.config.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@ConditionalOnBooleanProperty("kafka.enabled")
public class KafkaTopicsConfig {
    private final KafkaPropertyStorage kafkaPropertyStorage;

    public KafkaTopicsConfig(KafkaPropertyStorage kafkaPropertyStorage) {
        this.kafkaPropertyStorage = kafkaPropertyStorage;
    }

    @Bean
    NewTopic productCreateSagaTopic(){
        KafkaPropertyStorage.Topics.TopicSettings productCreateSaga =
                kafkaPropertyStorage.getTopics().getProductCreateSaga();

        return TopicBuilder
                .name(
                        productCreateSaga.getName()
                )
                .replicas(
                        productCreateSaga.getReplicas()
                )
                .partitions(
                        productCreateSaga.getNumPartitions()
                )
                .config(
                        TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG,
                        String.valueOf(productCreateSaga.getInSyncReplicas())
                ).build();
    }

    @Bean
    NewTopic productEventsTopic(){
        KafkaPropertyStorage.Topics.TopicSettings topicSettings =
                kafkaPropertyStorage.getTopics().getProductCreateSaga();

        return TopicBuilder
                .name(
                        topicSettings.getName()
                )
                .replicas(
                        topicSettings.getReplicas()
                )
                .partitions(
                        topicSettings.getNumPartitions()
                )
                .config(
                        TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG,
                        String.valueOf(topicSettings.getInSyncReplicas())
                ).build();
    }
}
