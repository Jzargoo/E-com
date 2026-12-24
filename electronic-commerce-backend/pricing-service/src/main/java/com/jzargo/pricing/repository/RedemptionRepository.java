package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.promotion.promoCode.Redemption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RedemptionRepository extends JpaRepository<Redemption, Long> {
    boolean existsByUserIdAndPromoCode_Code(String userId, String promoCodeCode);
}