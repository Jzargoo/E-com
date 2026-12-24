package com.jzargo.pricing.entity.promotion.promoCode;

import jakarta.persistence.*;
import liquibase.license.User;
import lombok.*;

import java.time.Instant;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table
@Builder
public class ActivePromoCode {
    @Id
    private Long id;

    @Builder.Default
    private Integer UsageCount = 1;

    private Instant expirationDate;

    private String userId;

    @ManyToOne
    @JoinColumn(name = "promo_code_id")
    private PromoCode promoCode;
}