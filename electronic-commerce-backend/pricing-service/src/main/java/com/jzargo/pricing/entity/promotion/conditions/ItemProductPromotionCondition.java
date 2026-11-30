package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Data
public class ItemProductPromotionCondition implements PromotionConditions{
    private final int items;
    private final long productId;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getProductIdQuantity(productId) >= items;
    }
}
