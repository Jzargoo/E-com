package com.jzargo.pricing.entity.promotion.promoCode;

import com.jzargo.pricing.entity.RedemptionStatus;
import com.jzargo.pricing.entity.promotion.Promotion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Redemption {
    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private PromoCode promoCode;

    @ManyToOne(fetch = FetchType.LAZY)
    private Promotion promotion;

    @Enumerated(EnumType.STRING)
    private RedemptionStatus status;

    private Instant expiresAt;
    private String userId;
    private Long orderId;
    private Instant RedemptionAt;
}