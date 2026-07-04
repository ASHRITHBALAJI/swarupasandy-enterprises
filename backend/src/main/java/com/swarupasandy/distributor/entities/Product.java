package com.swarupasandy.distributor.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String category; // e.g., Emulsion, Enamel, Primer

    private String color;

    private String bucketSize; // e.g., 1L, 4L, 10L, 20L

    @Column(precision = 10, scale = 2)
    private BigDecimal importPrice;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal sellingPrice;

    @Column(nullable = false)
    private Double gstPercentage; // e.g., 5.0, 12.0, 18.0, 28.0

    private String productCode;

    private String hsnCode;
}
