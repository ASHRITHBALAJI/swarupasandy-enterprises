package com.swarupasandy.distributor.repositories;

import com.swarupasandy.distributor.entities.PaymentTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    
    @EntityGraph(attributePaths = {"invoice", "buyer"})
    Page<PaymentTransaction> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"invoice", "buyer"})
    Page<PaymentTransaction> findByInvoiceIdOrderByPaymentDateDesc(Long invoiceId, Pageable pageable);
}
