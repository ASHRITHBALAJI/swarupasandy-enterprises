package com.swarupasandy.distributor.services;

import com.swarupasandy.distributor.dto.PaymentTransactionRequest;
import com.swarupasandy.distributor.dto.PaymentTransactionResponse;
import com.swarupasandy.distributor.dto.StockUpdateDto;
import com.swarupasandy.distributor.entities.Buyer;
import com.swarupasandy.distributor.entities.Invoice;
import com.swarupasandy.distributor.entities.InvoiceStatus;
import com.swarupasandy.distributor.entities.PaymentStatus;
import com.swarupasandy.distributor.entities.PaymentTransaction;
import com.swarupasandy.distributor.repositories.BuyerRepository;
import com.swarupasandy.distributor.repositories.InvoiceRepository;
import com.swarupasandy.distributor.repositories.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransactionService {

    private final PaymentTransactionRepository transactionRepository;
    private final InvoiceRepository invoiceRepository;
    private final BuyerRepository buyerRepository;

    @Transactional
    public PaymentTransactionResponse createPaymentTransaction(PaymentTransactionRequest request) {
        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));

        Buyer buyer = buyerRepository.findById(request.getBuyerId())
                .orElseThrow(() -> new IllegalArgumentException("Buyer not found"));

        if (!invoice.getBuyer().getId().equals(buyer.getId())) {
            throw new IllegalArgumentException("Payment buyer does not match invoice buyer");
        }

        if (invoice.getInvoiceStatus() == InvoiceStatus.CANCELLED) {
            throw new IllegalArgumentException("Cannot apply payment to cancelled invoice");
        }

        if (request.getAmount().compareTo(invoice.getGrandTotal().subtract(invoice.getPaidAmount())) > 0) {
            throw new IllegalArgumentException("Payment amount exceeds outstanding invoice balance");
        }

        PaymentTransaction transaction = PaymentTransaction.builder()
                .invoice(invoice)
                .buyer(buyer)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .referenceNumber(request.getReferenceNumber())
                .paymentDate(LocalDateTime.now())
                .build();

        PaymentTransaction savedTransaction = transactionRepository.save(transaction);

        invoice.setPaidAmount(invoice.getPaidAmount().add(request.getAmount()));
        invoice.setPaymentStatus(resolvePaymentStatus(invoice));
        if (invoice.getPaidAmount().compareTo(invoice.getGrandTotal()) >= 0) {
            invoice.setInvoiceStatus(InvoiceStatus.PAID);
        } else {
            invoice.setInvoiceStatus(InvoiceStatus.PARTIALLY_PAID);
        }
        invoiceRepository.save(invoice);

        buyer.setPendingAmount(buyer.getPendingAmount().subtract(request.getAmount()));
        if (buyer.getPendingAmount().compareTo(java.math.BigDecimal.ZERO) < 0) {
            buyer.setPendingAmount(java.math.BigDecimal.ZERO);
        }
        buyerRepository.save(buyer);

        return mapToResponse(savedTransaction);
    }

    public Page<PaymentTransactionResponse> getTransactionsByInvoiceId(Long invoiceId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.findByInvoiceIdOrderByPaymentDateDesc(invoiceId, pageable)
                .map(this::mapToResponse);
    }

    private PaymentStatus resolvePaymentStatus(Invoice invoice) {
        if (invoice.getPaidAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return PaymentStatus.PENDING;
        }
        if (invoice.getPaidAmount().compareTo(invoice.getGrandTotal()) >= 0) {
            return PaymentStatus.PAID;
        }
        return PaymentStatus.PARTIALLY_PAID;
    }

    private PaymentTransactionResponse mapToResponse(PaymentTransaction transaction) {
        return PaymentTransactionResponse.builder()
                .id(transaction.getId())
                .invoiceId(transaction.getInvoice().getId())
                .buyerId(transaction.getBuyer().getId())
                .amount(transaction.getAmount())
                .paymentMethod(transaction.getPaymentMethod())
                .referenceNumber(transaction.getReferenceNumber())
                .paymentDate(transaction.getPaymentDate())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
