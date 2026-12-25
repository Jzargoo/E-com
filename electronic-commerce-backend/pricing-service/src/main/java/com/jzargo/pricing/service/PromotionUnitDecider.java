package com.jzargo.pricing.service;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import com.jzargo.pricing.entity.promotion.Promotion;

import java.math.BigDecimal;

public interface PromotionUnitDecider {
    Promotion findTheMostBenefitableByProductId(PromotionContext promotionContext, Long productId);

    BigDecimal findProductBasePrice(Long productId);
    Promotion findTheMostBenefitableByShopId(PromotionContext promotionContext, Integer shopId, Long productId);

    Promotion findCampaignByProductId(PromotionContext promotionContext, Long productId);
}
