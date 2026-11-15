package com.jzargo.pricing.entity.promotion.action;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PromotionActionName {
    public static final String FIXED_ACTION = "FIXED_PROMOTION_ACTION";
    public static final String PERCENTAGE_ACTION = "PERCENTAGE_PROMOTION_ACTION";
    public static final String CHAINED_ACTION = "CHAINED_PROMOTION_ACTION";
}
