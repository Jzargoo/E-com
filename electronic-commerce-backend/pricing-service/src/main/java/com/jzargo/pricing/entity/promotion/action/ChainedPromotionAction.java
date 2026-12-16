package com.jzargo.pricing.entity.promotion.action;


import com.jzargo.pricing.dto.PromotionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Arrays;

@Data
@NoArgsConstructor
public class ChainedPromotionAction implements PromotionAction {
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
