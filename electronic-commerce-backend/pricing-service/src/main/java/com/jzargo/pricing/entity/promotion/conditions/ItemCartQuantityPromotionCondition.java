package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Data
public class ItemCartQuantityPromotionCondition implements PromotionConditions{

    private final int items;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getAllItemsQuantity() >= items;
    }
}
