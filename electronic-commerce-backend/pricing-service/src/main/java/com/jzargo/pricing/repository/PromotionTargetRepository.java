package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.promotion.PromotionTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotionTargetRepository extends JpaRepository<PromotionTarget, Long> {
    List<PromotionTarget> findAllByProductId(Long productId);
}
