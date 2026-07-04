package com.swarupasandy.distributor.controllers;

import com.swarupasandy.distributor.dto.BuyerDto;
import com.swarupasandy.distributor.services.BuyerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buyers")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public class BuyerController {

    private final BuyerService service;

    @PostMapping
    public ResponseEntity<BuyerDto> createBuyer(@Valid @RequestBody BuyerDto dto) {
        return ResponseEntity.ok(service.createBuyer(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BuyerDto> updateBuyer(
            @PathVariable Long id,
            @Valid @RequestBody BuyerDto dto
    ) {
        return ResponseEntity.ok(service.updateBuyer(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBuyer(@PathVariable Long id) {
        service.deleteBuyer(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BuyerDto> getBuyerById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getBuyerById(id));
    }

    @GetMapping
    public ResponseEntity<Page<BuyerDto>> getAllBuyers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(service.getAllBuyers(page, size, district, search));
    }
}
