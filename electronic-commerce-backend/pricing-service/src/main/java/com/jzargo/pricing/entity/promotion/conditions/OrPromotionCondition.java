package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;

import java.util.Arrays;

public class OrPromotionCondition implements  PromotionConditions {
    private final PromotionConditions[] promotionConditions;

    public  OrPromotionCondition(PromotionConditions... conditions) {
        this.promotionConditions = conditions;
    }

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return Arrays.stream(promotionConditions).parallel()
                .anyMatch(promotionCondition -> promotionCondition.checkCondition(promotionContext));
    }
}
