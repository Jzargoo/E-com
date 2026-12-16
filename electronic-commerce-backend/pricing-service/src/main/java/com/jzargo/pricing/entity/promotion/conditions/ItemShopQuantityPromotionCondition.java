package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemShopQuantityPromotionCondition implements PromotionConditions{
    private Integer itemShopQuantity;
    private Integer shopId;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getShopItemsQuantity(shopId) >= itemShopQuantity;
    }

}
