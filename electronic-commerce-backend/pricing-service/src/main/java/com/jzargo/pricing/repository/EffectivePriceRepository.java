package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.EffectivePrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EffectivePriceRepository extends JpaRepository<EffectivePrice, Long> {
    Optional<EffectivePrice> findByProductId(Long productId);
}
