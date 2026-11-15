package com.jzargo.pricing.entity.promotion;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PromoCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String code;
    @ManyToOne(fetch = FetchType.LAZY)
    private Promotion promotion;
    @Column(nullable = false)
    private Long usageLimit;
    @Builder.Default
    private Long usedCount = 0L;

}
