package com.jzargo.pricing.dto.promotion.conditions;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public final class MinOrderAmountPromotionCondition implements PromotionConditions{
    private BigDecimal minOrderAmount;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getActualPrice().compareTo(minOrderAmount) <= 0;
    }
}
