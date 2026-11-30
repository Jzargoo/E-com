package com.jzargo.pricing.service;


import com.jzargo.pricing.dto.PromotionContext;
import com.jzargo.pricing.entity.promotion.Promotion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PriceServiceImpl implements PriceService {

    private final PromotionUnitDecider decider;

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
        Layer1Result result = calculateLayer1(context);

        return  result.subtotalAfterLayer1();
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

        return new Layer1Result(pricedItems, totalPrice);
    }

}