package com.jzargo.pricing.service;


import java.math.BigDecimal;

public interface PriceService {
    BigDecimal calculatePrice(Long productId);
}