package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.promotion.ProductPromotionTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPromotionTargetRepository extends JpaRepository<ProductPromotionTarget, Long> {
    List<ProductPromotionTarget> findAllByProductId(Long productId);
}
