package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.NoArgsConstructor;

public class TruePromotionCondition implements PromotionConditions{
    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return true;
    }
}
