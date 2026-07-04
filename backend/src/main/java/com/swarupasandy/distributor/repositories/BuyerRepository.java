package com.swarupasandy.distributor.repositories;

import com.swarupasandy.distributor.entities.Buyer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BuyerRepository extends JpaRepository<Buyer, Long> {

    Page<Buyer> findByIsDeletedFalse(Pageable pageable);

    Page<Buyer> findByDistrictAndIsDeletedFalse(String district, Pageable pageable);

    @Query("SELECT b FROM Buyer b WHERE b.isDeleted = false AND " +
           "(LOWER(b.buyerName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.shopName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.phoneNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Buyer> searchBuyers(@Param("searchTerm") String searchTerm, Pageable pageable);

    long countByIsDeletedFalse();

    @Query("SELECT COALESCE(SUM(b.pendingAmount), 0) FROM Buyer b WHERE b.isDeleted = false")
    java.math.BigDecimal sumPendingAmount();
}
