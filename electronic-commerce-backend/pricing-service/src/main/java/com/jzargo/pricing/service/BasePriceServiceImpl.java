package com.jzargo.pricing.service;

import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;
import com.jzargo.pricing.entity.BasePriceHistory;
import com.jzargo.pricing.entity.ProductInfo;
import com.jzargo.pricing.repository.BasePriceHistoryRepository;
import com.jzargo.pricing.repository.ProductInfoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BasePriceServiceImpl implements BasePriceService {
    private final BasePriceHistoryRepository basePriceHistoryRepository;
    private final ProductInfoRepository productInfoRepository;

    public BasePriceServiceImpl(BasePriceHistoryRepository basePriceHistoryRepository, ProductInfoRepository productInfoRepository) {
        this.basePriceHistoryRepository = basePriceHistoryRepository;
        this.productInfoRepository = productInfoRepository;
    }

    @Override
    @Transactional
    public Long publishBasePrice(PricingCommand command) {

        ProductInfo info = ProductInfo.builder()
                .shopId(command.getShopId())
                .productId(command.getProductId())
                .build();


        BasePriceHistory basePrice = BasePriceHistory.builder()
                .price(command.getStockPrice())
                .build();

        info.addBasePrice(basePrice);

        return productInfoRepository.save(info).getId();
    }

    @Override
    @Transactional
    public void compensateBasePrice(PricingCompensationCommand command) {
        productInfoRepository.deleteAllByProductId(command.getProductId());
    }
}
