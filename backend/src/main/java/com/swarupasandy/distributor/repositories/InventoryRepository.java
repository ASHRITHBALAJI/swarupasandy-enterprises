package com.swarupasandy.distributor.repositories;

import com.swarupasandy.distributor.entities.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductId(Long productId);

    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.currentStock < i.lowStockThreshold")
    long countByCurrentStockLessThanLowStockThreshold();
}
