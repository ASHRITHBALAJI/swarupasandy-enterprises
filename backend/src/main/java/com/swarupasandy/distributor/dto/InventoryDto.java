package com.swarupasandy.distributor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InventoryDto {
    private Long id;
    private ProductDto product;
    private Integer currentStock;
    private Integer lowStockThreshold;
    private LocalDateTime updatedAt;
}
