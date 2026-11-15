package com.jzargo.pricing.entity.promotion.conditions;


import com.jzargo.pricing.dto.PromotionContext;

import java.util.Arrays;

public class AndPromotionCondition implements PromotionConditions {
    private final PromotionConditions[] promotionConditions;


    public AndPromotionCondition(PromotionConditions... conditions) {
        this.promotionConditions = conditions;
    }


    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return Arrays.stream(promotionConditions).parallel()
                .allMatch(promotionCondition -> promotionCondition.checkCondition(promotionContext));
    }
}
