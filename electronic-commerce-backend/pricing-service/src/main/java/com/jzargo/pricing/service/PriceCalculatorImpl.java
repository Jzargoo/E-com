package com.jzargo.pricing.service;


import com.jzargo.pricing.dto.promotion.PromotionContext;
import com.jzargo.pricing.entity.Status;
import com.jzargo.pricing.entity.promotion.promoCode.ActivePromoCode;
import com.jzargo.pricing.entity.promotion.Promotion;
import com.jzargo.pricing.helper.GlobalLogger;
import com.jzargo.pricing.repository.ActivePromoCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PriceCalculatorImpl implements PriceCalculator {

    private final PromotionUnitDecider decider;
    private final ActivePromoCodeRepository activePromoCodeRepository;

    public record PricedItem(
            Long skuId,
            Integer shopId,
            int quantity,
            BigDecimal unitBasePrice,
            BigDecimal unitPriceAfterLayer1,
            BigDecimal lineAmountAfterLayer1,
            Long promotionIdFromLayer1
    ) {}

    public record Layer1Result(
            List<PricedItem> items,
            BigDecimal subtotalAfterLayer1
    ) {}

    @Override
    public BigDecimal calculatePrice(PromotionContext context) {

        GlobalLogger.logStartingProcessing("calculating price");

        Layer1Result result = calculateLayer1(context); // shop-level/product-level/campaigns

        return calculateLayer2(context, result);
    }

    private BigDecimal calculateLayer2(PromotionContext context, Layer1Result result) {

        Optional<ActivePromoCode> activePromoCode = activePromoCodeRepository.findByIdAndUserIdAndStatus(
                    context.getActivePromoCodeId(),
                    context.getUser().getId(),
                    Status.ACTIVE
                );

        if (activePromoCode.isEmpty()) {

            GlobalLogger.finishProcessing("calculating price from the layer 2 (promo is not found)");

            return result.subtotalAfterLayer1();

        } else {

            var active = activePromoCode.get();

            Promotion promotion = active.getPromoCode().getPromotion();

            context.setActualPrice(result.subtotalAfterLayer1());

            if (promotion.getConditions().checkCondition(context)) {

                GlobalLogger.finishProcessing("calculating price from the layer 2 (promo is applied)");

                return promotion.getActions().calculatePromotionPrice(result.subtotalAfterLayer1(), context);

            } else {

                GlobalLogger.finishProcessing("calculating price from the layer 2 (promo is not satisfied)");

                return  result.subtotalAfterLayer1();
            }

        }

    }

    private Layer1Result calculateLayer1(PromotionContext context) {
        List<PricedItem> pricedItems = new ArrayList<>();

        for (PromotionContext.PricingItem item : context.getItems()) {
            BigDecimal productBasePrice = decider.findProductBasePrice(item.getSkuId());

            Promotion productPromotion = decider.findTheMostBenefitableByProductId(context, item.getSkuId());
            Promotion shopPromotion = decider.findTheMostBenefitableByShopId(context, item.getShopId(), item.getSkuId());
            Promotion campaign = decider.findCampaignByProductId(context, item.getSkuId());

            Promotion best = new Promotion.PromotionComparator(context, productBasePrice)
                    .findMax(productPromotion, shopPromotion, campaign);

            BigDecimal promotedPrice = (best != null)
                    ? best.getActions().calculatePromotionPrice(productBasePrice, context)
                    : productBasePrice;

            BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());
            BigDecimal lineAmount = promotedPrice.multiply(quantity);

            pricedItems.add(new PricedItem(
                    item.getSkuId(),
                    item.getShopId(),
                    item.getQuantity(),
                    productBasePrice,
                    promotedPrice,
                    lineAmount,
                    best != null ? best.getId() : null
            ));
        }

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (PricedItem pricedItem : pricedItems) {
            totalPrice = totalPrice.add(pricedItem.lineAmountAfterLayer1());
        }

        GlobalLogger.finishProcessing("calculated price from the layer 1: " + totalPrice);

        return new Layer1Result(pricedItems, totalPrice);
    }
}