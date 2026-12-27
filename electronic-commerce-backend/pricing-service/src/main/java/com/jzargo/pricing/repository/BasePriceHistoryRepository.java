package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.BasePriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BasePriceHistoryRepository extends JpaRepository<BasePriceHistory, Long> {
    boolean existsByProductInfo_ProductId(Long productInfoProductId);
}
