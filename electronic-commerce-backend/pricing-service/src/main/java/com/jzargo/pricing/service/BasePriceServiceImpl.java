package com.jzargo.pricing.service;

import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;
import com.jzargo.pricing.entity.BasePriceHistory;
import com.jzargo.pricing.entity.ProductInfo;
import com.jzargo.pricing.helper.GlobalLogger;
import com.jzargo.pricing.repository.BasePriceHistoryRepository;
import com.jzargo.pricing.repository.MessageRepository;
import com.jzargo.pricing.repository.ProductInfoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class BasePriceServiceImpl implements BasePriceService {
    private final BasePriceHistoryRepository basePriceHistoryRepository;
    private final ProductInfoRepository productInfoRepository;
    private final MessageRepository messageRepository;

    public BasePriceServiceImpl(BasePriceHistoryRepository basePriceHistoryRepository, ProductInfoRepository productInfoRepository, MessageRepository messageRepository) {
        this.basePriceHistoryRepository = basePriceHistoryRepository;
        this.productInfoRepository = productInfoRepository;
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional
    public void publishBasePrice(PricingCommand command, String ik) {

        if (messageRepository.existsByMessageId(ik)) {
            GlobalLogger.logRepeatedMessage(ik);
            return ;
        }

        ProductInfo info = ProductInfo.builder()
                .shopId(command.getShopId())
                .productId(command.getProductId())
                .build();


        BasePriceHistory basePrice = BasePriceHistory.builder()
                .price(command.getStockPrice())
                .build();

        info.addBasePrice(basePrice);

        productInfoRepository.save(info);

        messageRepository.save(
                com.jzargo.pricing.entity.Message.builder()
                        .messageId(ik)
                        .createdAt(Instant.now())
                        .build()
        );

        GlobalLogger.logCreatedCommand(
                command.getProductId()
        );

    }

    @Override
    @Transactional
    public void compensateBasePrice(PricingCompensationCommand command, String ik) {

        if (messageRepository.existsByMessageId(ik)) {
            GlobalLogger.logRepeatedMessage(ik);
            return ;
        }

        productInfoRepository.deleteAllByProductId(command.getProductId());

        messageRepository.save(
                com.jzargo.pricing.entity.Message.builder()
                        .messageId(ik)
                        .createdAt(Instant.now())
                        .build()
        );

        GlobalLogger.logCreatedCommand(
                command.getProductId()
        );

    }
}
