package com.jzargo.pricing.service;


import com.jzargo.pricing.dto.promotion.PromotionContext;

import java.math.BigDecimal;

public interface PriceCalculator {
    BigDecimal calculatePrice( PromotionContext context);
}