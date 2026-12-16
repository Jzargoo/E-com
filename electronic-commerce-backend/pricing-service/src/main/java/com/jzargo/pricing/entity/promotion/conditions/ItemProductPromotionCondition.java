package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemProductPromotionCondition implements PromotionConditions{
    private int items;
    private long productId;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getProductIdQuantity(productId) >= items;
    }
}
