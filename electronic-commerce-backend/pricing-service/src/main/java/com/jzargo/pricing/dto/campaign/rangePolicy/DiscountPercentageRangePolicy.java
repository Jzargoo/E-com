package com.jzargo.pricing.dto.campaign.rangePolicy;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public final class DiscountPercentageRangePolicy implements DiscountRangePolicy{

    private BigDecimal minPercent;
    private BigDecimal maxPercent;

    @Override
    public boolean isAllowed(BigDecimal value) {
        return value != null
                && value.compareTo(minPercent) >= 0
                && value.compareTo(maxPercent) <= 0;
    }
}
