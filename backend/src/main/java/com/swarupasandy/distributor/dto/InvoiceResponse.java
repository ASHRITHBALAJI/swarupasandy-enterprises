package com.swarupasandy.distributor.dto;

import com.swarupasandy.distributor.entities.InvoiceStatus;
import com.swarupasandy.distributor.entities.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceResponse {
    private Long id;
    private String invoiceNumber;
    private Long buyerId;
    private String buyerName;
    private String buyerAddress;
    private String buyerGstNumber;
    private String buyerState;
    private String buyerStateCode;
    private String buyerPhone;
    private InvoiceStatus invoiceStatus;
    private BigDecimal subTotal;
    private BigDecimal gstTotal;
    private BigDecimal grandTotal;
    private BigDecimal paidAmount;
    private PaymentStatus paymentStatus;
    private LocalDateTime createdAt;
    private List<InvoiceItemResponse> items;
    private String poNumber;
    private LocalDate poDate;
    private String despatchThrough;
    private String vehicleNo;
}
