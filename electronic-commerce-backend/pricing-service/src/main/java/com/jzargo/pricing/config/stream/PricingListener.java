package com.jzargo.pricing.config.stream;

import com.jzargo.core.StreamCustomHeaders;
import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;
import com.jzargo.pricing.helper.GlobalLogger;
import com.jzargo.pricing.service.BasePriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import java.util.Objects;
import java.util.function.Consumer;

@Configuration
@RequiredArgsConstructor
public class PricingListener {

    private final BasePriceService basePriceService;

    @Bean
    Consumer<Message<PricingCommand>> processPricingCommand() {
        return pricingCommand -> {

            GlobalLogger.logStartingProcessing(
                    "pricing command with product id " + pricingCommand.getPayload().getProductId()
            );

            String ik = new String(
                    (byte[]) Objects.requireNonNull(
                            pricingCommand.getHeaders().get(StreamCustomHeaders.IDEMPOTENCY_KEY)
                    )
            );

            PricingCommand payload = pricingCommand.getPayload();

            basePriceService.publishBasePrice(payload, ik);

            GlobalLogger.logCreatedCommand(
                    pricingCommand.getPayload().getProductId()
            );
        };
    }

    @Bean
    Consumer<Message<PricingCompensationCommand>> processPricingCompensationCommand() {
        return pricingCompensationCommand -> {

            GlobalLogger.logStartingProcessing(
                    "compensation pricing command with product id " + pricingCompensationCommand.getPayload().getProductId()
            );

            String ik = new String(
                    (byte[]) Objects.requireNonNull(
                            pricingCompensationCommand.getHeaders().get(StreamCustomHeaders.IDEMPOTENCY_KEY)
                    )
            );

            PricingCompensationCommand payload = pricingCompensationCommand.getPayload();

            basePriceService.compensateBasePrice(payload, ik);

            GlobalLogger.finishProcessing("compensation pricing command with product id " + payload.getProductId());
        };
    }

    @Bean
    Consumer<Message<Object>> processUnknownObject() {
        return objectMessage -> GlobalLogger.logUnknownMessage();
    }


}