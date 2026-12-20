package com.jzargo.pricing.config.stream.kafka;

import lombok.*;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

import java.util.Collections;
import java.util.Map;

public class KafkaStreamBinderCondition implements Condition {

    @Override
    public boolean matches(ConditionContext context, @NonNull AnnotatedTypeMetadata metadata) {
        Map<String, BinderProps> binders = Binder.get(context.getEnvironment())
                .bind("spring.cloud.stream.binders", Bindable.mapOf(String.class, BinderProps.class))
                .orElse(Collections.emptyMap());

        return binders.values().stream()
                .anyMatch(b -> "kafka".equals(b.getType()));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BinderProps {
        private String type;
    }
}
