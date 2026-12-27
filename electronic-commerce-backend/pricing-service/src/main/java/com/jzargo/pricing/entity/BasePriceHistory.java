package com.jzargo.pricing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Table
@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BasePriceHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal price;
    @Column(nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @ManyToOne
    @JoinColumn(nullable = false, name = "product_info_id", referencedColumnName = "productId")
    private ProductInfo  productInfo;
}