package com.jzargo.pricing.stream;

import com.jzargo.core.StreamCustomHeaders;
import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;
import com.jzargo.pricing.helper.GlobalLogger;
import com.jzargo.pricing.repository.MessageRepository;
import com.jzargo.pricing.service.BasePriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;

@Configuration
@RequiredArgsConstructor
public class PricingListener {

    private final BasePriceService basePriceService;

    @Bean
    Consumer<Message<PricingCommand>> processPricingCommand() {
        return pricingCommand -> {

            String ik = new String(
                    (byte[]) Objects.requireNonNull(
                            pricingCommand.getHeaders().get(StreamCustomHeaders.IDEMPOTENCY_KEY)
                    )
            );

            PricingCommand payload = pricingCommand.getPayload();

            basePriceService.publishBasePrice(payload, ik);
        };
    }

    @Bean
    Consumer<Message<PricingCompensationCommand>> processPricingCompensationCommand() {
        return pricingCompensationCommand -> {

            String ik = new String(
                    (byte[]) Objects.requireNonNull(
                            pricingCompensationCommand.getHeaders().get(StreamCustomHeaders.IDEMPOTENCY_KEY)
                    )
            );

            PricingCompensationCommand payload = pricingCompensationCommand.getPayload();

            basePriceService.compensateBasePrice(payload, ik);
        };
    }

    @Bean
    Consumer<Message<Object>> processUnknownObject() {
        return objectMessage -> GlobalLogger.logUnknownMessage();
    }


}