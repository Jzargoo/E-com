package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;

public class ItemShopQuantityPromotionCondition implements PromotionConditions{
    private Integer itemShopQuantity;
    private Integer shopId;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getShopItemsQuantity(shopId) >= itemShopQuantity;
    }

}
