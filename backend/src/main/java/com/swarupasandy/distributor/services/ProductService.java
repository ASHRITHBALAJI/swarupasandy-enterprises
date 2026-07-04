package com.swarupasandy.distributor.services;

import com.swarupasandy.distributor.dto.ProductDto;
import com.swarupasandy.distributor.entities.Inventory;
import com.swarupasandy.distributor.entities.Product;
import com.swarupasandy.distributor.repositories.InventoryRepository;
import com.swarupasandy.distributor.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;
    private final InventoryRepository inventoryRepository;

    @Transactional
    public ProductDto createProduct(ProductDto dto) {
        Product product = Product.builder()
                .name(dto.getName())
                .brand(dto.getBrand() != null ? dto.getBrand() : "")
                .category(dto.getCategory() != null ? dto.getCategory() : "")
                .color(dto.getColor())
                .bucketSize(dto.getSize())
                .importPrice(dto.getBuyPrice())
                .sellingPrice(dto.getSellPrice())
                .gstPercentage(dto.getGstPercentage())
                .productCode(dto.getProductCode())
                .hsnCode(dto.getHsnCode())
                .isDeleted(false)
                .build();

        product = repository.save(product);

        // Auto-create inventory record
        Inventory inventory = Inventory.builder()
                .product(product)
                .currentStock(0)
                .lowStockThreshold(10) // default
                .updatedAt(LocalDateTime.now())
                .build();
        inventoryRepository.save(inventory);

        return mapToDto(product);
    }

    public ProductDto updateProduct(Long id, ProductDto dto) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(dto.getName());
        product.setBrand(dto.getBrand() != null ? dto.getBrand() : "");
        product.setCategory(dto.getCategory() != null ? dto.getCategory() : "");
        product.setColor(dto.getColor());
        product.setBucketSize(dto.getSize());
        product.setImportPrice(dto.getBuyPrice());
        product.setSellingPrice(dto.getSellPrice());
        product.setGstPercentage(dto.getGstPercentage());
        product.setProductCode(dto.getProductCode());
        product.setHsnCode(dto.getHsnCode());
        product.setUpdatedAt(LocalDateTime.now());

        return mapToDto(repository.save(product));
    }

    public void deleteProduct(Long id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setDeleted(true);
        repository.save(product);
    }

    public ProductDto getProductById(Long id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToDto(product);
    }

    public Page<ProductDto> getAllProducts(int page, int size, String search) {
        Page<Product> products;
        if (search != null && !search.trim().isEmpty()) {
            products = repository.findByNameContainingIgnoreCaseAndIsDeletedFalseOrBrandContainingIgnoreCaseAndIsDeletedFalse(search, search, PageRequest.of(page, size));
        } else {
            products = repository.findByIsDeletedFalse(PageRequest.of(page, size));
        }
        return products.map(this::mapToDto);
    }

    private ProductDto mapToDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .brand(product.getBrand())
                .category(product.getCategory())
                .color(product.getColor())
                .size(product.getBucketSize())
                .buyPrice(product.getImportPrice())
                .sellPrice(product.getSellingPrice())
                .gstPercentage(product.getGstPercentage())
                .productCode(product.getProductCode())
                .hsnCode(product.getHsnCode())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .isDeleted(product.isDeleted())
                .build();
    }
}
