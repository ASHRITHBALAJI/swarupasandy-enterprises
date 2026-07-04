package com.swarupasandy.distributor.controllers;

import com.swarupasandy.distributor.dto.PaymentTransactionRequest;
import com.swarupasandy.distributor.dto.PaymentTransactionResponse;
import com.swarupasandy.distributor.services.PaymentTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public class PaymentTransactionController {

    private final PaymentTransactionService service;

    @PostMapping
    public ResponseEntity<PaymentTransactionResponse> createPayment(
            @Valid @RequestBody PaymentTransactionRequest request
    ) {
        return ResponseEntity.ok(service.createPaymentTransaction(request));
    }

    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<Page<PaymentTransactionResponse>> getPaymentsByInvoice(
            @PathVariable Long invoiceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.getTransactionsByInvoiceId(invoiceId, page, size));
    }
}
