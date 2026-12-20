package com.jzargo.pricing.config.stream;

import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.cloud.function.context.MessageRoutingCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import static org.springframework.kafka.support.mapping.DefaultJacksonJavaTypeMapper.DEFAULT_CLASSID_FIELD_NAME;

@Configuration
@ConditionalOnBooleanProperty("spring.cloud.stream.enabled")
public class MessageRoutingCallbackConfiguration {

    @Bean
    public MessageRoutingCallback messageRoutingCallback() {
        return new MessageRoutingCallback() {
            @Override
            public String routingResult(Message<?> message) {
                String typeId = (String) message.getHeaders().get(DEFAULT_CLASSID_FIELD_NAME);

                String name = PricingCommand.class.getName();
                String compensationName = PricingCompensationCommand.class.getName();

                if (name.equals(typeId)) {
                    return "processPricingCommand";
                } else if (compensationName.equals(typeId)) {
                    return "processPricingCompensationCommand";
                } else {
                    return "processUnknownObject";
                }
            }
        };
    }
}