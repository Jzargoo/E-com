package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Data
@NoArgsConstructor
public class OrPromotionCondition implements  PromotionConditions {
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
