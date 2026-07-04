package com.swarupasandy.distributor.entities;

import com.swarupasandy.distributor.entities.InvoiceStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "invoices")
public class Invoice extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String invoiceNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private Buyer buyer;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItem> items;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal subTotal;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal gstTotal;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal grandTotal;

    @Column(precision = 12, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private InvoiceStatus invoiceStatus = InvoiceStatus.COMPLETED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(nullable = false)
    private String buyerNameSnapshot;

    @Column(columnDefinition = "TEXT")
    private String buyerAddressSnapshot;

    private String buyerGstNumberSnapshot;

    private String buyerStateSnapshot;

    private String buyerStateCodeSnapshot;

    private String buyerPhoneSnapshot;

    private String poNumber;

    private LocalDate poDate;

    private String despatchThrough;

    private String vehicleNo;
}
