package com.jzargo.pricing.entity.promotion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table
@Setter
@Getter
public class PromotionTarget {
    @Id
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    private Promotion promotion;

    private Long productId;
}
