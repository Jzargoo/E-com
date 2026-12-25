package com.jzargo.pricing.dto.promotion.conditions;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public final class ItemShopQuantityPromotionCondition implements PromotionConditions{
    private Integer itemShopQuantity;
    private Integer shopId;

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getShopItemsQuantity(shopId) >= itemShopQuantity;
    }

}
