package com.jzargo.inventory.repository;

import com.jzargo.inventory.entity.Inventory;
import com.jzargo.inventory.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductIdAndShopId(Long productId, Integer shopId);

    boolean existsByProductIdAndShopId(Long productId, Integer shopId);

    Optional<Inventory> findByProductId(Long productId);

    Optional<Inventory> findByProductIdAndShopIdAndStatus(Long productId, Integer shopId, Status status);
}
