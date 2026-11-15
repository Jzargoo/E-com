package com.jzargo.pricing.entity.promotion.conditions;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
public class ConditionType {
    public static final String MIN_ORDER_AMOUNT_CONDITION = "MIN_ORDER_AMOUNT_CONDITION";
    public static final String ITEM_QUANTITY_CONDITION = "ITEM_QUANTITY_CONDITION";
    public static final String USER_SEGMENT_CONDITION = "USER_SEGMENT_CONDITION";
    public static final String TIME_RANGE_CONDITION = "TIME_RANGE_CONDITION";
}