package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.promotion.ShopPromotionTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShopPromotionTargetRepository extends JpaRepository<ShopPromotionTarget,Long> {
}
