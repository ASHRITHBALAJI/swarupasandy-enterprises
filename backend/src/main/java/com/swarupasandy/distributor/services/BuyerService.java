package com.swarupasandy.distributor.services;

import com.swarupasandy.distributor.dto.BuyerDto;
import com.swarupasandy.distributor.entities.Buyer;
import com.swarupasandy.distributor.repositories.BuyerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BuyerService {

    private final BuyerRepository repository;

    public BuyerDto createBuyer(BuyerDto dto) {
        Buyer buyer = Buyer.builder()
                .buyerName(dto.getBuyerName())
                .shopName(dto.getShopName())
                .gstNumber(dto.getGstNumber())
                .phoneNumber(dto.getPhoneNumber())
                .whatsappNumber(dto.getWhatsappNumber())
                .district(dto.getDistrict())
                .address(dto.getAddress())
                .googleMapsLocation(dto.getGoogleMapsLocation())
                .creditLimit(dto.getCreditLimit() != null ? dto.getCreditLimit() : java.math.BigDecimal.ZERO)
                .build();
        
        Buyer saved = repository.save(buyer);
        return mapToDto(saved);
    }

    public BuyerDto updateBuyer(Long id, BuyerDto dto) {
        Buyer buyer = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));
        
        buyer.setBuyerName(dto.getBuyerName());
        buyer.setShopName(dto.getShopName());
        buyer.setGstNumber(dto.getGstNumber());
        buyer.setPhoneNumber(dto.getPhoneNumber());
        buyer.setWhatsappNumber(dto.getWhatsappNumber());
        buyer.setDistrict(dto.getDistrict());
        buyer.setAddress(dto.getAddress());
        buyer.setGoogleMapsLocation(dto.getGoogleMapsLocation());
        if (dto.getCreditLimit() != null) {
            buyer.setCreditLimit(dto.getCreditLimit());
        }

        Buyer updated = repository.save(buyer);
        return mapToDto(updated);
    }

    public void deleteBuyer(Long id) {
        Buyer buyer = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));
        buyer.setDeleted(true);
        repository.save(buyer);
    }

    public BuyerDto getBuyerById(Long id) {
        Buyer buyer = repository.findById(id)
                .filter(b -> !b.isDeleted())
                .orElseThrow(() -> new RuntimeException("Buyer not found"));
        return mapToDto(buyer);
    }

    public Page<BuyerDto> getAllBuyers(int page, int size, String district, String search) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Buyer> buyers;

        if (search != null && !search.isEmpty()) {
            buyers = repository.searchBuyers(search, pageable);
        } else if (district != null && !district.isEmpty()) {
            buyers = repository.findByDistrictAndIsDeletedFalse(district, pageable);
        } else {
            buyers = repository.findByIsDeletedFalse(pageable);
        }

        return buyers.map(this::mapToDto);
    }

    private BuyerDto mapToDto(Buyer buyer) {
        return BuyerDto.builder()
                .id(buyer.getId())
                .buyerName(buyer.getBuyerName())
                .shopName(buyer.getShopName())
                .gstNumber(buyer.getGstNumber())
                .phoneNumber(buyer.getPhoneNumber())
                .whatsappNumber(buyer.getWhatsappNumber())
                .district(buyer.getDistrict())
                .address(buyer.getAddress())
                .googleMapsLocation(buyer.getGoogleMapsLocation())
                .creditLimit(buyer.getCreditLimit())
                .pendingAmount(buyer.getPendingAmount())
                .totalPurchases(buyer.getTotalPurchases())
                .lastOrderDate(buyer.getLastOrderDate())
                .build();
    }
}
