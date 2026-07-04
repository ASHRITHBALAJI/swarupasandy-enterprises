package com.swarupasandy.distributor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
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
public class ProductDto {
    private Long id;

    @NotBlank(message = "Product name is required")
    private String name;

    private String brand;
    private String category;
    private String color;
    private String size; // maps to bucketSize

    @NotNull(message = "Buy price is required")
    @PositiveOrZero(message = "Buy price cannot be negative")
    private BigDecimal buyPrice;

    @NotNull(message = "Sell price is required")
    @PositiveOrZero(message = "Sell price cannot be negative")
    private BigDecimal sellPrice;

    @NotNull(message = "GST percentage is required")
    @PositiveOrZero(message = "GST percentage cannot be negative")
    private Double gstPercentage;

    private String productCode;
    private String hsnCode;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isDeleted;
}
