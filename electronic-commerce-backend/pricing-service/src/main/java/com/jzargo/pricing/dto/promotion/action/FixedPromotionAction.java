package com.jzargo.pricing.dto.promotion.action;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import jakarta.validation.ValidationException;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public final class FixedPromotionAction implements PromotionAction {
    private BigDecimal promotionPrice;
    private BigDecimal floorPrice;

    public FixedPromotionAction(BigDecimal promotionPrice, BigDecimal floorPrice) {

        if (promotionPrice == null || floorPrice == null || promotionPrice.signum() == -1 || floorPrice.signum() == -1) {
            throw new ValidationException("promotionPrice or floorPrice is null or negative");
        }

        this.promotionPrice = promotionPrice;
        this.floorPrice = floorPrice;
    }


    @Override
    public BigDecimal calculatePromotionPrice(BigDecimal price, PromotionContext context) {
        return price.subtract(promotionPrice).max(floorPrice);
    }
}
