package com.jzargo.pricing.service;

import com.jzargo.pricing.dto.DiscountCreateAndUpdateDto;
import com.jzargo.pricing.exception.ShopDoesNotOwnDiscount;

public interface PromotionService {
    Long addDiscount(DiscountCreateAndUpdateDto request, Integer shopId);
    void cancelDiscount(Long discountId, Integer shopId) throws ShopDoesNotOwnDiscount;
}
