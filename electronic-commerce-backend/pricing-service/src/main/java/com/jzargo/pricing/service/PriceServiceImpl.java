package com.jzargo.pricing.service;


import com.jzargo.pricing.dto.PromotionContext;
import com.jzargo.pricing.entity.BasePriceHistory;
import com.jzargo.pricing.entity.promotion.ProductPromotionTarget;
import com.jzargo.pricing.entity.promotion.Promotion;
import com.jzargo.pricing.repository.BasePriceHistoryRepository;
import com.jzargo.pricing.repository.PromotionTargetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PriceServiceImpl implements PriceService {

    private final PromotionTargetRepository promotionTargetRepository;
    private final BasePriceHistoryRepository basePriceHistoryRepository;

    @Override
    public BigDecimal calculatePrice(PromotionContext context) {


    }
}