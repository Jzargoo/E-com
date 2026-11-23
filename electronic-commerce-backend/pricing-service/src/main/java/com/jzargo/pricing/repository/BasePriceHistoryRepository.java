package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.BasePriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BasePriceHistoryRepository extends JpaRepository<BasePriceHistory, Long> {

    List<BasePriceHistory> findAllByProductId(Long productId);
}
