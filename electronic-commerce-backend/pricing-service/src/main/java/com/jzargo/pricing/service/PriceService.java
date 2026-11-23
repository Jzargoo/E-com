package com.jzargo.pricing.service;


import com.jzargo.pricing.dto.PromotionContext;

import java.math.BigDecimal;

public interface PriceService {
    BigDecimal calculatePrice( PromotionContext context);
}