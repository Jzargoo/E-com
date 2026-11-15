package com.jzargo.pricing.entity.promotion.action;


import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.jzargo.pricing.dto.PromotionContext;

import java.math.BigDecimal;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(name = PromotionActionName.FIXED_ACTION,  value = FixedPromotionAction.class),
        @JsonSubTypes.Type(name = PromotionActionName.CHAINED_ACTION,  value = ChainedPromotionAction.class),
        @JsonSubTypes.Type(name = PromotionActionName.PERCENTAGE_ACTION,  value = PercentagePromotionAction.class)

})
@FunctionalInterface
public interface PromotionAction {
    BigDecimal calculatePromotionPrice(BigDecimal price, PromotionContext context);
}
