package com.swarupasandy.distributor.services;

import com.swarupasandy.distributor.dto.InventoryDto;
import com.swarupasandy.distributor.dto.StockTransactionDto;
import com.swarupasandy.distributor.dto.StockUpdateDto;
import com.swarupasandy.distributor.entities.Inventory;
import com.swarupasandy.distributor.entities.Product;
import com.swarupasandy.distributor.entities.StockTransaction;
import com.swarupasandy.distributor.entities.TransactionType;
import com.swarupasandy.distributor.repositories.InventoryRepository;
import com.swarupasandy.distributor.repositories.ProductRepository;
import com.swarupasandy.distributor.repositories.StockTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockTransactionRepository transactionRepository;
    private final ProductRepository productRepository;

    public Page<InventoryDto> getAllInventory(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return inventoryRepository.findAll(pageable).map(this::mapToDto);
    }

    public InventoryDto getInventoryByProductId(Long productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseGet(() -> createDefaultInventoryForProduct(productId));
        return mapToDto(inventory);
    }

    private Inventory createDefaultInventoryForProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        Inventory inventory = Inventory.builder()
                .product(product)
                .currentStock(0)
                .lowStockThreshold(10)
                .build();
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public InventoryDto addStock(Long productId, StockUpdateDto dto, TransactionType type) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseGet(() -> createDefaultInventoryForProduct(productId));

        inventory.setCurrentStock(inventory.getCurrentStock() + dto.getQuantity());
        Inventory updatedInventory = inventoryRepository.save(inventory);

        StockTransaction transaction = StockTransaction.builder()
                .inventory(updatedInventory)
                .transactionType(type)
                .quantity(dto.getQuantity())
                .reference(dto.getReference())
                .remarks(dto.getRemarks())
                .build();
        transactionRepository.save(transaction);

        return mapToDto(updatedInventory);
    }

    @Transactional
    public InventoryDto deductStock(Long productId, StockUpdateDto dto, TransactionType type) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseGet(() -> createDefaultInventoryForProduct(productId));

        if (inventory.getCurrentStock() < dto.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        inventory.setCurrentStock(inventory.getCurrentStock() - dto.getQuantity());
        Inventory updatedInventory = inventoryRepository.save(inventory);

        StockTransaction transaction = StockTransaction.builder()
                .inventory(updatedInventory)
                .transactionType(type)
                .quantity(dto.getQuantity())
                .reference(dto.getReference())
                .remarks(dto.getRemarks())
                .build();
        transactionRepository.save(transaction);

        return mapToDto(updatedInventory);
    }

    public Page<StockTransactionDto> getTransactionHistory(Long productId, int page, int size) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Inventory not found for product"));
        
        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.findByInventoryIdOrderByTimestampDesc(inventory.getId(), pageable)
                .map(this::mapTransactionToDto);
    }

    private InventoryDto mapToDto(Inventory inventory) {
        com.swarupasandy.distributor.dto.ProductDto productDto = com.swarupasandy.distributor.dto.ProductDto.builder()
                .id(inventory.getProduct().getId())
                .name(inventory.getProduct().getName())
                .brand(inventory.getProduct().getBrand())
                .category(inventory.getProduct().getCategory())
                .color(inventory.getProduct().getColor())
                .size(inventory.getProduct().getBucketSize())
                .buyPrice(inventory.getProduct().getImportPrice())
                .sellPrice(inventory.getProduct().getSellingPrice())
                .gstPercentage(inventory.getProduct().getGstPercentage())
                .createdAt(inventory.getProduct().getCreatedAt())
                .updatedAt(inventory.getProduct().getUpdatedAt())
                .isDeleted(inventory.getProduct().isDeleted())
                .build();

        return InventoryDto.builder()
                .id(inventory.getId())
                .product(productDto)
                .currentStock(inventory.getCurrentStock())
                .lowStockThreshold(inventory.getLowStockThreshold())
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }

    private StockTransactionDto mapTransactionToDto(StockTransaction transaction) {
        return StockTransactionDto.builder()
                .id(transaction.getId())
                .inventoryId(transaction.getInventory().getId())
                .transactionType(transaction.getTransactionType())
                .quantity(transaction.getQuantity())
                .reference(transaction.getReference())
                .remarks(transaction.getRemarks())
                .timestamp(transaction.getTimestamp())
                .build();
    }
}
