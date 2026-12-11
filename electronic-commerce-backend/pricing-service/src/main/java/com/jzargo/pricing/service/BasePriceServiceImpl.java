package com.jzargo.pricing.service;

import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.pricing.entity.BasePriceHistory;
import com.jzargo.pricing.repository.BasePriceHistoryRepository;
import org.springframework.stereotype.Service;

@Service
public class BasePriceServiceImpl implements BasePriceService {
    private final BasePriceHistoryRepository basePriceHistoryRepository;

    public BasePriceServiceImpl(BasePriceHistoryRepository basePriceHistoryRepository) {
        this.basePriceHistoryRepository = basePriceHistoryRepository;
    }

    @Override
    public Long publishBasePrice(PricingCommand command) {
        BasePriceHistory build = BasePriceHistory.builder()
                .price(command.getStockPrice())
                .shopId(command.getShopId())
                .productId(command.getProductId())
                .build();

        return basePriceHistoryRepository.save(build).getId();
    }
}
