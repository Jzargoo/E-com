package com.jzargo.pricing.dto.campaign.rangePolicy;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Arrays;

@Data
@NoArgsConstructor
public final class OrDiscountRangePolicy implements DiscountRangePolicy{
    private DiscountRangePolicy[] discountRangePolicies;


    @Override
    public boolean isAllowed(BigDecimal requestedValue) {
        return Arrays.stream(discountRangePolicies)
                .anyMatch(discountPolicy -> discountPolicy.isAllowed(requestedValue));
    }
}
