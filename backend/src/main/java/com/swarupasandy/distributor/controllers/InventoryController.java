package com.swarupasandy.distributor.controllers;

import com.swarupasandy.distributor.dto.InventoryDto;
import com.swarupasandy.distributor.dto.StockTransactionDto;
import com.swarupasandy.distributor.dto.StockUpdateDto;
import com.swarupasandy.distributor.services.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public class InventoryController {

    private final InventoryService service;

    @GetMapping
    public ResponseEntity<Page<InventoryDto>> getAllInventory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.getAllInventory(page, size));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryDto> getInventoryByProductId(@PathVariable Long productId) {
        return ResponseEntity.ok(service.getInventoryByProductId(productId));
    }

    @PostMapping("/product/{productId}/add")
    public ResponseEntity<InventoryDto> addStock(
            @PathVariable Long productId,
            @RequestBody StockUpdateDto dto
    ) {
        return ResponseEntity.ok(service.addStock(productId, dto, com.swarupasandy.distributor.entities.TransactionType.MANUAL_ADJUSTMENT));
    }

    @PostMapping("/product/{productId}/deduct")
    public ResponseEntity<InventoryDto> deductStock(
            @PathVariable Long productId,
            @RequestBody StockUpdateDto dto
    ) {
        return ResponseEntity.ok(service.deductStock(productId, dto, com.swarupasandy.distributor.entities.TransactionType.MANUAL_ADJUSTMENT));
    }

    @GetMapping("/product/{productId}/transactions")
    public ResponseEntity<Page<StockTransactionDto>> getTransactionHistory(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.getTransactionHistory(productId, page, size));
    }
}
