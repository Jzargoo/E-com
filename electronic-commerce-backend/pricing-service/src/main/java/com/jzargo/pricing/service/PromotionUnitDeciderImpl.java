package com.jzargo.pricing.service;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import com.jzargo.pricing.entity.*;
import com.jzargo.pricing.entity.campaign.Campaign;
import com.jzargo.pricing.entity.campaign.CampaignEnrollment;
import com.jzargo.pricing.entity.promotion.ProductPromotionTarget;
import com.jzargo.pricing.entity.promotion.Promotion;
import com.jzargo.pricing.entity.promotion.ShopPromotionTarget;
import com.jzargo.pricing.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PromotionUnitDeciderImpl implements PromotionUnitDecider {


    private final ProductPromotionTargetRepository productPromotionTargetRepository;
    private final BasePriceHistoryRepository basePriceHistoryRepository;
    private final ShopPromotionTargetRepository shopPromotionTargetRepository;
    private final CampaignEnrollmentRepository campaignEnrollmentRepository;
    private final ProductInfoRepository productInfoRepository;

    @Override
    public Promotion findTheMostBenefitableByProductId(PromotionContext promotionContext, Long productId) {
        var basePrice = findProductBasePrice(productId);

        return productPromotionTargetRepository.findAllByProductId(productId)
                .stream()
                .map(ProductPromotionTarget::getPromotion)
                .filter(
                        promotion -> promotion.getConditions().checkCondition(promotionContext)
                )
                .filter(
                        promotion -> Instant.now().isBefore(promotion.getStoppedAt())
                )
                .filter(
                        promotion -> Status.ACTIVE.equals(promotion.getStatus())
                )
                .max(
                        new Promotion.PromotionComparator(promotionContext, basePrice)
                ).orElse(null);
    }

    @Override
    public BigDecimal findProductBasePrice(Long productId) {
        return productInfoRepository.findByProductId(productId)
                .stream()
                .flatMap(
                       info -> info.getBasePriceHistory().stream()
                )
                .max(
                        (first, second) -> {

                            if (first.getCreatedAt().isAfter(second.getCreatedAt())) {

                                return 1;

                            } else if (first.getCreatedAt().isBefore(second.getCreatedAt())) {

                                return -1;

                            }

                            return 0;
                        }
                ).map(BasePriceHistory::getPrice)
                .orElseThrow();
    }



    @Override
    public Promotion findTheMostBenefitableByShopId(PromotionContext promotionContext, Integer shopId, Long productId) {
        var basePrice = findProductBasePrice(productId);

        return shopPromotionTargetRepository.findAllByShopId(shopId)
                .stream()
                .map(ShopPromotionTarget::getPromotion)
                .filter(
                        promotion -> promotion.getConditions().checkCondition(promotionContext)
                )
                .max(
                        new Promotion.PromotionComparator(promotionContext, basePrice)
                ).orElse(null);
    }


    @Override
    public Promotion findCampaignByProductId(PromotionContext promotionContext, Long productId) {
        return campaignEnrollmentRepository.findByProductId(productId)
                .map(CampaignEnrollment::getCampaign)
                .map(Campaign::getPromotion)
                .filter(
                        promotion -> promotion.getConditions().checkCondition(promotionContext)
                )
                .orElse(null);
    }
}
