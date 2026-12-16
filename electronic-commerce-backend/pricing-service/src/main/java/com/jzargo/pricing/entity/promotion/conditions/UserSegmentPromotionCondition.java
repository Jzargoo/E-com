package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

public class UserSegmentPromotionCondition implements PromotionConditions{

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getUser().isVIP();
    }

}
