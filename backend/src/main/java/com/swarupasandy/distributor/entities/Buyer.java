package com.swarupasandy.distributor.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "buyers")
public class Buyer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String buyerName;

    @Column(nullable = false)
    private String shopName;

    private String gstNumber;

    @Column(nullable = false)
    private String phoneNumber;

    private String whatsappNumber;

    @Column(nullable = false)
    private String district;

    @Builder.Default
    private String state = "Telangana";

    @Builder.Default
    private String stateCode = "36";

    public String getState() {
        return state == null ? "Telangana" : state;
    }

    public String getStateCode() {
        return stateCode == null ? "36" : stateCode;
    }

    @Column(columnDefinition = "TEXT")
    private String address;

    private String googleMapsLocation;

    @Column(precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal creditLimit = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal pendingAmount = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalPurchases = BigDecimal.ZERO;

    private LocalDateTime lastOrderDate;

}
