package com.swarupasandy.distributor.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceRequest {

    @NotNull(message = "Buyer id is required")
    private Long buyerId;

    @NotEmpty(message = "Invoice items are required")
    private List<InvoiceItemRequest> items;

    private String invoiceStatus;
    private String paymentStatus;
    private BigDecimal initialPaymentAmount;
    private String paymentMethod;
    private String paymentReference;
    private String poNumber;
    private java.time.LocalDate poDate;
    private String despatchThrough;
    private String vehicleNo;
}
