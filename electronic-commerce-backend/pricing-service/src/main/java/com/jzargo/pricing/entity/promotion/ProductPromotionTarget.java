package com.jzargo.pricing.entity.promotion;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
@Getter
public class ProductPromotionTarget {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    private Promotion promotion;

    private Long productId;

    private Integer shopId;
}