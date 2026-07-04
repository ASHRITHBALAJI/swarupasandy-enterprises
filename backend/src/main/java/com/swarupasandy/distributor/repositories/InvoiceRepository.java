package com.swarupasandy.distributor.repositories;

import com.swarupasandy.distributor.entities.Invoice;
import com.swarupasandy.distributor.entities.PaymentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @EntityGraph(attributePaths = {"buyer", "items", "items.product"})
    Page<Invoice> findAll(Pageable pageable);

    long countByPaymentStatusNot(PaymentStatus status);

    @Query("SELECT COALESCE(SUM(i.grandTotal), 0) FROM Invoice i " +
            "WHERE i.createdAt >= :startDate AND i.createdAt < :endDate " +
            "AND i.invoiceStatus NOT IN (com.swarupasandy.distributor.entities.InvoiceStatus.DRAFT, com.swarupasandy.distributor.entities.InvoiceStatus.CANCELLED)")
    BigDecimal sumGrandTotalBetween(LocalDateTime startDate, LocalDateTime endDate);
}
