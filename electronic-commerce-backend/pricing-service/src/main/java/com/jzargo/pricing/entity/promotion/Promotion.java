package com.jzargo.pricing.entity.promotion;


import com.jzargo.pricing.dto.PromotionContext;
import com.jzargo.pricing.entity.Campaign;
import com.jzargo.pricing.entity.Status;
import com.jzargo.pricing.entity.promotion.action.PromotionAction;
import com.jzargo.pricing.entity.promotion.conditions.PromotionConditions;
import com.jzargo.pricing.entity.promotion.conditions.TruePromotionCondition;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString(exclude = {"shopPromotionTarget", "productPromotionTarget", "campaign"})
public class Promotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer priority;

    @Builder.Default
    @Column(name="ends_at")
    private Instant stoppedAt = Instant.now().plus(1, ChronoUnit.DAYS);

    //{
    //  "type": OR,
    //  "value":[
    //      {
    //          "type": MinOrderAmountCondition
    //      }
    //  ]
    //}
    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    private PromotionConditions conditions = new TruePromotionCondition();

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
    @Builder.Default
    private Status status = Status.ACTIVE;

    private BigDecimal budgetLimit;

    @Builder.Default
    private BigDecimal budgetUsed = BigDecimal.ZERO;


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

            int byPriority = Integer.compare(first.getPriority(), second.getPriority());

            if (byPriority != 0) {
                return byPriority;
            }

            BigDecimal firstPrice = first.getActions().calculatePromotionPrice(basePrice, context);
            BigDecimal secondPrice = second.getActions().calculatePromotionPrice(basePrice, context);

            return secondPrice.compareTo(firstPrice);

        }

        public Promotion findMax(Promotion... promotions) {
            return Arrays.stream(promotions)
                    .filter(Objects::nonNull)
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