package com.swarupasandy.distributor.dto;

import com.swarupasandy.distributor.entities.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StockTransactionDto {
    private Long id;
    private Long inventoryId;
    private TransactionType transactionType;
    private Integer quantity;
    private String reference;
    private String remarks;
    private LocalDateTime timestamp;
}
