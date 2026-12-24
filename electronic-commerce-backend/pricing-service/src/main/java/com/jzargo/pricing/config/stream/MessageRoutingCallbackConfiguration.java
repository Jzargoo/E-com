package com.jzargo.pricing.config.stream;

import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.cloud.function.context.MessageRoutingCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import java.nio.charset.StandardCharsets;

import static com.jzargo.core.StreamCustomHeaders.CLASSID_KEY;

@Configuration
@ConditionalOnBooleanProperty("spring.cloud.stream.enabled")
public class MessageRoutingCallbackConfiguration {

    @Bean
    public MessageRoutingCallback messageRoutingCallback() {
        return new MessageRoutingCallback() {
            @Override
            public String routingResult(Message<?> message) {
                Object typeId = message.getHeaders().get(CLASSID_KEY);

                String stringedTypeId = typeId instanceof byte[] raw
                        ? new String(raw, StandardCharsets.UTF_8)
                        : (String) typeId;

                String name = PricingCommand.class.getName();
                String compensationName = PricingCompensationCommand.class.getName();

                if (name.equals(stringedTypeId)) {
                    return "processPricingCommand";
                } else if (compensationName.equals(stringedTypeId)) {
                    return "processPricingCompensationCommand";
                } else {
                    return "processUnknownObject";
                }
            }
        };
    }
}