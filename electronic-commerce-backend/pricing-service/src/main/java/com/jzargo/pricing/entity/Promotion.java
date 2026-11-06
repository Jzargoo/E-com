package com.jzargo.pricing.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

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

    // Priority means whether discount will be summed or not
    // When priority equals the highest one will be applied
    // When priorities are different they will be summed in their order from 0
    private Integer priority;

    private Instant stoppedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> conditions;

    @OneToOne(mappedBy = "promotion")
    private Campaign campaign;
}