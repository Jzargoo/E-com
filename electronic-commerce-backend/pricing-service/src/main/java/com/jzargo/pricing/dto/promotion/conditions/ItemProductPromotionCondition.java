package com.jzargo.pricing.dto.promotion.conditions;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public final class ItemProductPromotionCondition implements PromotionConditions{
    private int items;
    private long productId;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getProductIdQuantity(productId) >= items;
    }
}
