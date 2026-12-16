package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MinOrderAmountPromotionCondition implements PromotionConditions{
    private BigDecimal minOrderAmount;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getActualPrice().compareTo(minOrderAmount) <= 0;
    }
}
