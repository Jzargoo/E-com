package com.jzargo.pricing.config.stream.kafka;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.KafkaHeaderMapper;
import org.springframework.kafka.support.SimpleKafkaHeaderMapper;

import java.util.Map;

import static org.springframework.kafka.support.mapping.DefaultJacksonJavaTypeMapper.DEFAULT_CLASSID_FIELD_NAME;

@Configuration
@ConditionalOnBooleanProperty("spring.cloud.stream.enabled")
public class BinderHeaderMapperConfiguration {

    @Bean
    @Conditional(KafkaStreamBinderCondition.class)
    public KafkaHeaderMapper  KafkaHeaderMapper() {
        SimpleKafkaHeaderMapper headerMapper = new SimpleKafkaHeaderMapper();
        headerMapper.setRawMappedHeaders(Map.of(
                DEFAULT_CLASSID_FIELD_NAME, true
        ));
        return headerMapper;
    }
}
