package com.jzargo.pricing.entity.promotion.action;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class FixedPromotionAction implements PromotionAction {
    private final BigDecimal promotionPrice;
    private final BigDecimal floorPrice;

    @Override
    public BigDecimal calculatePromotionPrice(BigDecimal price, PromotionContext context) {
        return price.subtract(promotionPrice).max(floorPrice);
    }
}
