package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
public class MinOrderAmountPromotionCondition implements PromotionConditions{
    private BigDecimal minOrderAmount;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getBasePrice().compareTo(minOrderAmount) <= 0;
    }
}
