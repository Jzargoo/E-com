package com.jzargo.pricing.entity.promotion.action;

import com.jzargo.pricing.dto.PromotionContext;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
@NoArgsConstructor
public class PercentagePromotionAction implements PromotionAction {
    private BigDecimal promotionPercentage;
    private BigDecimal floorPrice;

    public PercentagePromotionAction(BigDecimal promotionPercentageValue, BigDecimal floorPrice) {
        if (
                promotionPercentageValue.compareTo(new BigDecimal(0)) <= 0 ||
                        promotionPercentageValue.compareTo(new BigDecimal(100)) > 0

        ) {
            throw new IllegalArgumentException("Promotion percentage must be greater than or equal to 0 or less than 100");
        }

        this.promotionPercentage = promotionPercentageValue.divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
        this.floorPrice = floorPrice;

    }

    @Override
    public BigDecimal calculatePromotionPrice(BigDecimal price,  PromotionContext context) {
        var discount = price.multiply(promotionPercentage);

        return price.subtract(discount).max(floorPrice);
    }
}
