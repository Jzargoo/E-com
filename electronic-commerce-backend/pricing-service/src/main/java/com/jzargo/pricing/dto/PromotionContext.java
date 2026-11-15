package com.jzargo.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PromotionContext {

    private List<PricingItem> items;
    private UserContext user;
    private LocalTime time;
    private String promoCode;

    public Integer getAllItemsQuantity() {
        return items.stream().map(PricingItem::getQuantity)
                .reduce(0, Integer::sum);
    }

    public Integer getShopItemsQuantity(Integer shopId) {
        return items.stream()
                .filter(
                        pricingItem -> pricingItem.getShopId().equals(shopId)
                )
                .map(PricingItem::getQuantity)
                .reduce(0, Integer::sum);
    }

    public int getProductIdQuantity(long productId) {
        return items.stream()
                .filter(item -> item.getSkuId().equals(productId))
                .findFirst()
                .map(PricingItem::getQuantity)
                .orElse(0);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PricingItem {
        private Long skuId;
        private Integer shopId;
        private BigDecimal basePrice;
        private int quantity;
    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserContext {
        private boolean isVIP;
    }

    public BigDecimal getBasePrice() {
        return items.stream()
                .map(
                        pricingItem ->
                                pricingItem.getBasePrice().multiply(new BigDecimal(pricingItem.getQuantity()))
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
