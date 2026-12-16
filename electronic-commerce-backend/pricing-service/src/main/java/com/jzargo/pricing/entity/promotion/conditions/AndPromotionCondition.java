package com.jzargo.pricing.entity.promotion.conditions;


import com.jzargo.pricing.dto.PromotionContext;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Data
@NoArgsConstructor
public class AndPromotionCondition implements PromotionConditions {
    private PromotionConditions[] promotionConditions;


    public AndPromotionCondition(PromotionConditions... conditions) {
        this.promotionConditions = conditions;
    }


    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return Arrays.stream(promotionConditions).parallel()
                .allMatch(promotionCondition -> promotionCondition.checkCondition(promotionContext));
    }
}
