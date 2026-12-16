package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCartQuantityPromotionCondition implements PromotionConditions{

    private int items;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getAllItemsQuantity() >= items;
    }
}
