package com.jzargo.pricing.entity.promotion.conditions;


import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.jzargo.pricing.dto.PromotionContext;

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
                name = ConditionType.MIN_ORDER_AMOUNT_CONDITION,
                value = MinOrderAmountPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.MIN_ORDER_AMOUNT_CONDITION,
                value = MinOrderAmountPromotionCondition.class
        ),
        @JsonSubTypes.Type(
                name = ConditionType.TIME_RANGE_CONDITION,
                value = TimeRangePromotionCondition.class
        )
})
@FunctionalInterface
public interface PromotionConditions {
    boolean checkCondition(PromotionContext promotionContext);
}
