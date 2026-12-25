package com.jzargo.pricing.dto.promotion;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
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

    @NotNull
    @NotEmpty
    private List<PricingItem> items;
    @Null(message = "Unknown properties")
    private UserContext user;
    @Null(message = "Unknown property")
    private LocalTime time;
    private Long activePromoCodeId;
    @Null(message = "Unknown property")
    private BigDecimal actualPrice;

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
        private int quantity;
    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserContext {
        private boolean isVIP;
        private String id;
    }

}
