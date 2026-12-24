package com.jzargo.pricing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Table
@Entity
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    @Column(name = "shop_id")
    private Integer shopId;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PriceStatus status = PriceStatus.PENDING;

    @OneToMany(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY, mappedBy = "productInfo")
    @Builder.Default
    private List<BasePriceHistory> basePriceHistory = new ArrayList<>();

    public void addBasePrice(BasePriceHistory basePrice) {
        basePriceHistory.add(basePrice);
        basePrice.setProductInfo(this);
    }
}
