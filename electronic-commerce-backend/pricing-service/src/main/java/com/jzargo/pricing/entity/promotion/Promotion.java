package com.jzargo.pricing.entity.promotion;


import com.jzargo.pricing.dto.PromotionContext;
import com.jzargo.pricing.entity.Campaign;
import com.jzargo.pricing.entity.Status;
import com.jzargo.pricing.entity.promotion.action.PromotionAction;
import com.jzargo.pricing.entity.promotion.conditions.PromotionConditions;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;

@Getter
@Setter
@Entity
@Table
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Promotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Integer priority;

    private Instant stoppedAt;

    //{
    //  "type": OR,
    //  "value":[
    //      {
    //          "type": MinOrderAmountCondition
    //      }
    //  ]
    //}
    @JdbcTypeCode(SqlTypes.JSON)
    private PromotionConditions conditions;

    @JdbcTypeCode(SqlTypes.JSON)
    private PromotionAction actions;

    @OneToOne(mappedBy = "promotion", cascade = CascadeType.ALL)
    private Campaign campaign;

    @OneToOne(mappedBy = "promotion", cascade = CascadeType.ALL)
    private ProductPromotionTarget productPromotionTarget;

    @OneToOne(mappedBy = "promotion", cascade = CascadeType.ALL)
    private ShopPromotionTarget shopPromotionTarget;

    @Version
    @Builder.Default
    private long version = 0L;

    @Enumerated(EnumType.STRING)
    private Status status;

    private BigDecimal budgetLimit;
    private BigDecimal budgetUsed;


    public void setProductPromotionTarget(ProductPromotionTarget productPromotionTarget) {
        this.productPromotionTarget = productPromotionTarget;
        productPromotionTarget.setPromotion(this);
    }

    public void setShopPromotionTarget(ShopPromotionTarget shopPromotionTarget) {
        this.shopPromotionTarget = shopPromotionTarget;
        shopPromotionTarget.setPromotion(this);
    }

    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
        campaign.setPromotion(this);
    }

    @RequiredArgsConstructor
    public static class PromotionComparator implements Comparator<Promotion> {
        private final PromotionContext context;
        private final BigDecimal basePrice;

        @Override
        public int compare(Promotion first, Promotion second) {

            if (first.getPriority().equals(second.getPriority())) {
                return
                        first.getActions()
                                .calculatePromotionPrice(basePrice, context)
                                .subtract(
                                        second.getActions()
                                                .calculatePromotionPrice(basePrice, context)
                                ).signum();
            }

            return first.getPriority() - second.getPriority();

        }

        public Promotion findMax(Promotion... promotions) {
            return Arrays.stream(promotions)
                    .max(this)
                    .orElse(null);
        }
    }
}

// PRICING ENGINE

// layer 1:

// 1. Product-level promotion
// 2. Shop-level promotion
// 3. Campaign

// layer 2:

// 1. Order-level promotion
// 2. Cart-level promotion

// layer 3:

// 1. Promo code
// 2. Voucher

// the promotion of the same layer will be chosen by a priority. the most profitable for a customer will be chosen  if they equal

// a price for a next layer would be picked from a previous layer

// Then Math.min(floor_price, base price - sum_of_every_layer)