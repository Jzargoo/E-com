package com.jzargo.pricing.dto.promotion.conditions;


import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.jzargo.pricing.dto.promotion.PromotionContext;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(
                name = ConditionType.MIN_ORDER_AMOUNT_CONDITION,
                value = MinOrderAmountPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.CART_ITEMS_QUANTITY_CONDITION,
                value = ItemCartQuantityPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.SHOP_ITEMS_QUANTITY_CONDITION,
                value = ItemShopQuantityPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.USER_SEGMENT_CONDITION,
                value = UserSegmentPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.OR_CONDITION,
                value = OrPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.AND_CONDITION,
                value = AndPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.PRODUCT_ITEMS_QUANTITY_CONDITION,
                value = ItemProductPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.FALSE_CONDITION,
                value = FalsePromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.TRUE_CONDITION,
                value = TruePromotionCondition.class
        )
})
public sealed interface PromotionConditions permits
        TruePromotionCondition,  AndPromotionCondition,
        FalsePromotionCondition, OrPromotionCondition,
        ItemCartQuantityPromotionCondition, MinOrderAmountPromotionCondition,
        ItemProductPromotionCondition, UserSegmentPromotionCondition,
        ItemShopQuantityPromotionCondition {
    boolean checkCondition(PromotionContext promotionContext);
}
