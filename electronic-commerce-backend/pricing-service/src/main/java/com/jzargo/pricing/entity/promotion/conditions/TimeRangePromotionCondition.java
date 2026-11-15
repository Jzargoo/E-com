package com.jzargo.pricing.entity.promotion.conditions;

import com.jzargo.pricing.dto.PromotionContext;

import java.time.LocalTime;

public class TimeRangePromotionCondition implements PromotionConditions{
    private final LocalTime startTime;
    private final LocalTime endTime;

    public TimeRangePromotionCondition(LocalTime startTime, LocalTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @Override
    public boolean checkCondition(PromotionContext promotionContext) {
        return promotionContext.getTime().isAfter(startTime) && promotionContext.getTime().isBefore(endTime);
    }
}
