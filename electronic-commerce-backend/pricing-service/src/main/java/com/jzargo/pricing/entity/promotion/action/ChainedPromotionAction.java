package com.jzargo.pricing.entity.promotion.action;


import com.jzargo.pricing.dto.PromotionContext;

import java.math.BigDecimal;

public class ChainedPromotionAction implements PromotionAction {
    PromotionAction[] actions;

    public ChainedPromotionAction(PromotionAction... actions) {
        this.actions = actions;
    }


    @Override
    public BigDecimal calculatePromotionPrice(BigDecimal price, PromotionContext context) {
        BigDecimal result = price;

        for  (PromotionAction action : actions) {
            result = action.calculatePromotionPrice(result, context);
        }

        return result;
    }
}
