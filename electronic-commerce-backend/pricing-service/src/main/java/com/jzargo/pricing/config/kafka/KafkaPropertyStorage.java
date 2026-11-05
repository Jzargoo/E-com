package com.jzargo.pricing.config.kafka;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "kafka")
@ConditionalOnBooleanProperty("kafka.enabled")
public class KafkaPropertyStorage{
    @NotNull
    private Topics topics;
    @NotNull
    private String groupId;

    @Data
    public static class Topics{

        private TopicSettings productEventsTopic;

        private TopicSettings productCreateSaga;

        @Data
        public static class TopicSettings{
            @NotNull
            private String name;
            @NotNull
            private Integer numPartitions;
            @NotNull
            private Integer replicas;
            @NotNull
            private Integer inSyncReplicas;
        }
    }
}
