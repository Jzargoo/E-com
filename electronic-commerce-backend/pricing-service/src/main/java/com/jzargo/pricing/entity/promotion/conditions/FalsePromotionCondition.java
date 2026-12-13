package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;

public class FalsePromotionCondition implements PromotionConditions{

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return false;
    }
}
