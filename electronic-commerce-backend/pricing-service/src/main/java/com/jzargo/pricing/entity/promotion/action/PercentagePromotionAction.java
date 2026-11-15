package com.jzargo.pricing.entity.promotion.action;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class PercentagePromotionAction implements PromotionAction {
    private final BigDecimal promotionPercentage;
    private final BigDecimal floorPrice;

    @Override
    public BigDecimal calculatePromotionPrice(BigDecimal price,  PromotionContext context) {
        var discount = price.multiply(promotionPercentage);

        return price.subtract(discount).max(floorPrice);
    }
}
