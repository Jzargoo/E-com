package com.jzargo.pricing.mapper;


import com.jzargo.core.mapper.Mapper;
import com.jzargo.pricing.dto.DiscountCreateAndUpdateDto;
import com.jzargo.pricing.entity.Status;
import com.jzargo.pricing.entity.promotion.Promotion;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PromotionCreateAndUpdateMapper implements Mapper<DiscountCreateAndUpdateDto, Promotion> {

    @Override
    public Promotion map(DiscountCreateAndUpdateDto from) {
        return Promotion.builder()
                .name(from.getName())
                .actions(from.getActions())
                .budgetUsed(BigDecimal.ZERO)
                .budgetLimit(from.getBudgetLimit())
                .priority(from.getPriority())
                .conditions(from.getConditions())
                .stoppedAt(from.getEndTime())
                .status(Status.ACTIVE)
                .build();
    }
}
