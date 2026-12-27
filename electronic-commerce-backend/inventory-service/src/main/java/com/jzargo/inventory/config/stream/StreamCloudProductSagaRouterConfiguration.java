package com.jzargo.inventory.config.stream;

import com.jzargo.core.command.createProductSaga.CompensateInventoryCommand;
import com.jzargo.core.command.createProductSaga.InventoryCommand;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.cloud.function.context.MessageRoutingCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import java.nio.charset.StandardCharsets;

import static com.jzargo.core.StreamCustomHeaders.CLASSID_KEY;

@Configuration
@ConditionalOnBooleanProperty("spring.cloud.stream.enabled")
public class StreamCloudProductSagaRouterConfiguration {

    @Bean
    public MessageRoutingCallback messageRoutingCallback() {
        return new MessageRoutingCallback() {
            @Override
            public String routingResult(Message<?> message) {

                Object typeId = message.getHeaders().get(CLASSID_KEY);

                String stringedTypeId = typeId instanceof byte[] raw
                        ? new String(raw, StandardCharsets.UTF_8)
                        : (String) typeId;

                String name = InventoryCommand.class.getName();

                String compensationName = CompensateInventoryCommand.class.getName();

                if (stringedTypeId != null && stringedTypeId.equals(name)) return "processInventoryCommand";
                if (stringedTypeId != null && stringedTypeId.equals(compensationName))
                    return "processCompensationInventoryCommand";
                else return "processUnknownCommand";

            }
        };
    }
}
