package com.jzargo.pricing.dto;

import com.jzargo.pricing.entity.promotion.action.PromotionAction;
import com.jzargo.pricing.entity.promotion.conditions.PromotionConditions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiscountCreateAndUpdateDto {
    private PromotionAction actions;
    private PromotionConditions conditions;
    private Long productId;
    private String name;
    private Integer priority;
    private Instant endTime;
    private BigDecimal budgetLimit;
    private PromotionType type;
}
