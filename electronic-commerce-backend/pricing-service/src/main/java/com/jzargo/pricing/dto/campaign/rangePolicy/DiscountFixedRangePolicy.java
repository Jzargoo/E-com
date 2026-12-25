package com.jzargo.pricing.dto.campaign.rangePolicy;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public final class DiscountFixedRangePolicy implements DiscountRangePolicy {
    private BigDecimal minValue;
    private BigDecimal maxValue;

    @Override
    public boolean isAllowed(BigDecimal value) {
        return value != null
                && value.compareTo(minValue) >= 0
                && value.compareTo(maxValue) <= 0;
    }
}
