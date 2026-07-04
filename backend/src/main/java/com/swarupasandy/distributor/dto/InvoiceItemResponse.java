package com.swarupasandy.distributor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceItemResponse {
    private Long id;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPriceSnapshot;
    private Double gstPercentageSnapshot;
    private BigDecimal totalPrice;
    private String productCode;
    private String hsnCode;
}
