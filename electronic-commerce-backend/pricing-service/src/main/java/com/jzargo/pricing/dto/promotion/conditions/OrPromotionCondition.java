package com.jzargo.pricing.dto.promotion.conditions;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Data
@NoArgsConstructor
public final class OrPromotionCondition implements  PromotionConditions {
    private PromotionConditions[] promotionConditions;

    public  OrPromotionCondition(PromotionConditions... conditions) {
        this.promotionConditions = conditions;
    }

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return Arrays.stream(promotionConditions).parallel()
                .anyMatch(promotionCondition -> promotionCondition.checkCondition(promotionContext));
    }
}
