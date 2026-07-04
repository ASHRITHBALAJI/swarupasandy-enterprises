package com.swarupasandy.distributor.repositories;

import com.swarupasandy.distributor.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByIsDeletedFalse(Pageable pageable);
    Page<Product> findByNameContainingIgnoreCaseAndIsDeletedFalseOrBrandContainingIgnoreCaseAndIsDeletedFalse(String name, String brand, Pageable pageable);
}
