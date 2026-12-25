package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.Status;
import com.jzargo.pricing.entity.promotion.promoCode.ActivePromoCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActivePromoCodeRepository extends JpaRepository<ActivePromoCode, Long> {
    Optional<ActivePromoCode> findByIdAndUserId(Long activePromoCodeId, String id);

    Optional<ActivePromoCode> findByIdAndUserIdAndStatus(Long id, String userId, Status status);
}
