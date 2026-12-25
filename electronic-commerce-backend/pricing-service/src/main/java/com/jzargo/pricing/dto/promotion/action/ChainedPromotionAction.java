package com.jzargo.pricing.dto.promotion.action;


import com.jzargo.pricing.dto.promotion.PromotionContext;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public final class ChainedPromotionAction implements PromotionAction {
    private PromotionAction[] actions;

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
