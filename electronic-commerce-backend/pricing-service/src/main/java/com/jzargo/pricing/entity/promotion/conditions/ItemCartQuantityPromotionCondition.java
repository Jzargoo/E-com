package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ItemCartQuantityPromotionCondition implements PromotionConditions{

    private final int items;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getAllItemsQuantity() >= items;
    }
}
