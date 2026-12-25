package com.jzargo.pricing.dto.campaign.rangePolicy;

import java.math.BigDecimal;

public sealed interface DiscountRangePolicy permits
        AndDiscountRangePolicy, DiscountFixedRangePolicy,
        DiscountPercentageRangePolicy, OrDiscountRangePolicy {

    boolean isAllowed(BigDecimal requestedValue);
}
