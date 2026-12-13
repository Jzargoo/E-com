package com.jzargo.pricing.entity.promotion.conditions;


import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ConditionType {
    public static final String MIN_ORDER_AMOUNT_CONDITION = "MIN_ORDER_AMOUNT_CONDITION";
    public static final String PRODUCT_ITEMS_QUANTITY_CONDITION = "PRODUCT_ITEMS_QUANTITY_CONDITION";
    public static final String CART_ITEMS_QUANTITY_CONDITION = "CART_ITEMS_QUANTITY_CONDITION";
    public static final String SHOP_ITEMS_QUANTITY_CONDITION = "SHOP_ITEMS_QUANTITY_CONDITION";
    public static final String USER_SEGMENT_CONDITION = "USER_SEGMENT_CONDITION";
    public static final String OR_CONDITION = "OR_CONDITION";
    public static final String AND_CONDITION = "AND_CONDITION";
    public static final String FALSE_CONDITION = "FALSE_CONDITION";
    public static final String TRUE_CONDITION = "TRUE_CONDITION";
}