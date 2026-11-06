package com.jzargo.pricing.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Entity
@Table
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class EffectivePrice {
    @Id
    private Long id;
    private Long productId;
    private BigDecimal basePrice;
    private BigDecimal finalPrice;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> breakdown;
    @Version
    private Long version;
    private Instant calculatedAt;
}
