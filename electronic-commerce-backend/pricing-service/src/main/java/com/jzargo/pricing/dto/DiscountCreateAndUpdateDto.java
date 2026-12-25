package com.jzargo.pricing.dto;

import com.jzargo.pricing.dto.promotion.action.PromotionAction;
import com.jzargo.pricing.dto.promotion.conditions.PromotionConditions;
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
    private Integer priority;
    private BigDecimal budgetLimit;
    private Long productId;
    private Instant endTime;
    private PromotionType type;
}
