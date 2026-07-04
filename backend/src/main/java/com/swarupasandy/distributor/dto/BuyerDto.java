package com.swarupasandy.distributor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BuyerDto {
    private Long id;

    @NotBlank(message = "Buyer name is required")
    private String buyerName;

    private String shopName;

    private String gstNumber;

    private String phoneNumber;

    private String whatsappNumber;

    private String district;

    private String address;
    private String googleMapsLocation;
    private BigDecimal creditLimit;
    private BigDecimal pendingAmount;
    private BigDecimal totalPurchases;
    private LocalDateTime lastOrderDate;
}
