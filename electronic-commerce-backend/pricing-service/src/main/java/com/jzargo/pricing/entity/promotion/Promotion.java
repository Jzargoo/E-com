package com.jzargo.pricing.entity.promotion;


import com.jzargo.pricing.entity.Campaign;
import com.jzargo.pricing.entity.promotion.action.PromotionAction;
import com.jzargo.pricing.entity.promotion.conditions.PromotionConditions;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table
public class Promotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private PromotionType type;

    @Enumerated(EnumType.STRING)
    private PromotionScope scope;


    private BigDecimal discountValue;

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
    private PromotionAction action;

    @OneToOne(mappedBy = "promotion")
    private Campaign campaign;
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

// if NORMAL_MODE: a price for a next layer would be picked from a previous layer

// if PARALLEL_MODE: a price for every layer would be picked from a base price.

// Then Math.min(floor_price, base price - sum_of_every_layer)