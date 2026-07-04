package com.swarupasandy.distributor.repositories;

import com.swarupasandy.distributor.entities.StockTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {
    
    @EntityGraph(attributePaths = {"inventory", "inventory.product"})
    Page<StockTransaction> findByInventoryIdOrderByTimestampDesc(Long inventoryId, Pageable pageable);
}
