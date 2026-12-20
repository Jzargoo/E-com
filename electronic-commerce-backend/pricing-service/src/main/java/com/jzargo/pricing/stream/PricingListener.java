package com.jzargo.pricing.stream;

import com.jzargo.core.KafkaCustomHeaders;
import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;
import com.jzargo.pricing.helper.GlobalLogger;
import com.jzargo.pricing.repository.MessageRepository;
import com.jzargo.pricing.service.BasePriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Arrays;
import java.util.function.Consumer;

@Configuration
@RequiredArgsConstructor
public class PricingListener {

    private final BasePriceService basePriceService;
    private final MessageRepository messageRepository;

    @Bean
    @Transactional
    Consumer<Message<PricingCommand>> processPricingCommand() {
        return pricingCommand -> {

            String ik = Arrays.toString((
                    (byte[]) pricingCommand.getHeaders().get(KafkaCustomHeaders.IDEMPOTENCY_KEY)
            ));

            if (messageRepository.existsByMessageId(ik)) {
                GlobalLogger.logRepeatedMessage(ik);
                return;
            }

            PricingCommand payload = pricingCommand.getPayload();

            basePriceService.publishBasePrice(payload);

            messageRepository.save(
                    com.jzargo.pricing.entity.Message.builder()
                            .messageId(ik)
                            .createdAt(Instant.now())
                            .build()
            );

            GlobalLogger.logCreatedCommand(
                    payload.getProductId()
            );

        };
    }

    @Bean
    @Transactional
    Consumer<Message<PricingCompensationCommand>> processPricingCompensationCommand() {
        return pricingCompensationCommand -> {

            String ik = Arrays.toString((
                    (byte[]) pricingCompensationCommand.getHeaders().get(KafkaCustomHeaders.IDEMPOTENCY_KEY)
            ));

            if (messageRepository.existsByMessageId(ik)) {
                GlobalLogger.logRepeatedMessage(ik);
                return;
            }

            PricingCompensationCommand payload = pricingCompensationCommand.getPayload();

            basePriceService.compensateBasePrice(payload);

            messageRepository.save(
                    com.jzargo.pricing.entity.Message.builder()
                            .messageId(ik)
                            .createdAt(Instant.now())
                            .build()
            );

            GlobalLogger.logCreatedCommand(
                    payload.getProductId()
            );

        };
    }

    @Bean
    Consumer<Message<Object>> processUnknownObject() {
        return objectMessage -> GlobalLogger.logUnknownMessage();
    }


}