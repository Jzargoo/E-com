package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserSegmentPromotionCondition implements PromotionConditions{

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getUser().isVIP();
    }

}
