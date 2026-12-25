package com.jzargo.pricing.dto.promotion.conditions;

import com.jzargo.pricing.dto.promotion.PromotionContext;

public final class FalsePromotionCondition implements PromotionConditions{

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return false;
    }
}
