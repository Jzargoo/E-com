package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.ProductInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface ProductInfoRepository extends JpaRepository<ProductInfo, Long> {
    void deleteAllByProductId(Long productId);

    Optional<ProductInfo> findByProductId(Long productId);

    boolean existsByProductId(Long productId);
}
