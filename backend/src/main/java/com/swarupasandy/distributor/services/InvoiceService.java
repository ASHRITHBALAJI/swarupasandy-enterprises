package com.swarupasandy.distributor.services;

import com.swarupasandy.distributor.dto.InvoiceItemRequest;
import com.swarupasandy.distributor.dto.InvoiceRequest;
import com.swarupasandy.distributor.dto.InvoiceResponse;
import com.swarupasandy.distributor.dto.InvoiceItemResponse;
import com.swarupasandy.distributor.dto.StockUpdateDto;
import com.swarupasandy.distributor.entities.Buyer;
import com.swarupasandy.distributor.entities.Invoice;
import com.swarupasandy.distributor.entities.InvoiceItem;
import com.swarupasandy.distributor.entities.InvoiceStatus;
import com.swarupasandy.distributor.entities.PaymentStatus;
import com.swarupasandy.distributor.entities.Product;
import com.swarupasandy.distributor.repositories.BuyerRepository;
import com.swarupasandy.distributor.repositories.InventoryRepository;
import com.swarupasandy.distributor.repositories.InvoiceRepository;
import com.swarupasandy.distributor.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final BuyerRepository buyerRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryService inventoryService;

    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest request) {
        Buyer buyer = buyerRepository.findById(request.getBuyerId())
                .orElseThrow(() -> new IllegalArgumentException("Buyer not found"));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Invoice items are required");
        }

        String invoiceNumber = generateInvoiceNumber();

        List<InvoiceItem> invoiceItems = request.getItems().stream()
                .map(this::buildInvoiceItem)
                .collect(Collectors.toList());

        BigDecimal subTotal = invoiceItems.stream()
                .map(InvoiceItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal gstTotal = invoiceItems.stream()
                .map(item -> item.getUnitPriceSnapshot()
                        .multiply(BigDecimal.valueOf(item.getGstPercentageSnapshot() / 100.0)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal grandTotal = subTotal.add(gstTotal);

        InvoiceStatus invoiceStatus = resolveInvoiceStatus(request.getInvoiceStatus());
        PaymentStatus paymentStatus = resolvePaymentStatus(request.getPaymentStatus());

        Invoice invoice = Invoice.builder()
                .invoiceNumber(invoiceNumber)
                .buyer(buyer)
                .items(invoiceItems)
                .subTotal(subTotal)
                .gstTotal(gstTotal)
                .grandTotal(grandTotal)
                .paidAmount(BigDecimal.ZERO)
                .invoiceStatus(invoiceStatus)
                .paymentStatus(paymentStatus)
                .buyerNameSnapshot(buyer.getBuyerName())
                .buyerAddressSnapshot(buyer.getAddress())
                .buyerGstNumberSnapshot(buyer.getGstNumber())
                .buyerStateSnapshot(buyer.getState())
                .buyerStateCodeSnapshot(buyer.getStateCode())
                .buyerPhoneSnapshot(buyer.getPhoneNumber())
                .poNumber(request.getPoNumber())
                .poDate(request.getPoDate())
                .despatchThrough(request.getDespatchThrough())
                .vehicleNo(request.getVehicleNo())
                .build();

        invoiceItems.forEach(item -> item.setInvoice(invoice));

        if (invoiceStatus != InvoiceStatus.DRAFT && invoiceStatus != InvoiceStatus.CANCELLED) {
            invoiceItems.forEach(this::validateInventory);
            invoiceItems.forEach(item -> inventoryService.deductStock(item.getProduct().getId(), StockUpdateDto.builder()
                    .quantity(item.getQuantity())
                    .reference("Invoice " + invoiceNumber)
                    .remarks("Invoice stock deduction")
                    .build(), com.swarupasandy.distributor.entities.TransactionType.INVOICE_SALE));

            buyer.setTotalPurchases(buyer.getTotalPurchases().add(grandTotal));
            buyer.setPendingAmount(buyer.getPendingAmount().add(grandTotal));
            buyer.setLastOrderDate(LocalDateTime.now());
            buyerRepository.save(buyer);
        }

        Invoice savedInvoice = invoiceRepository.save(invoice);
        return mapToResponse(savedInvoice);
    }

    @Transactional(readOnly = true)
    public Page<InvoiceResponse> getInvoices(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
        return invoiceRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getRecentInvoices(int limit) {
        Pageable pageable = PageRequest.of(0, limit, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
        return invoiceRepository.findAll(pageable).getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
        return mapToResponse(invoice);
    }

    private InvoiceItem buildInvoiceItem(InvoiceItemRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        BigDecimal unitPrice = product.getSellingPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        return InvoiceItem.builder()
                .product(product)
                .quantity(request.getQuantity())
                .unitPriceSnapshot(unitPrice)
                .gstPercentageSnapshot(product.getGstPercentage())
                .totalPrice(totalPrice)
                .build();
    }

    private void validateInventory(InvoiceItem item) {
        inventoryRepository.findByProductId(item.getProduct().getId())
                .filter(inventory -> inventory.getCurrentStock() >= item.getQuantity())
                .orElseThrow(() -> new IllegalArgumentException("Insufficient stock for product: " + item.getProduct().getBrand() + " " + item.getProduct().getCategory()));
    }

    private PaymentStatus resolvePaymentStatus(String paymentStatus) {
        if (paymentStatus == null || paymentStatus.isBlank()) {
            return PaymentStatus.PENDING;
        }
        try {
            return PaymentStatus.valueOf(paymentStatus.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return PaymentStatus.PENDING;
        }
    }

    private InvoiceStatus resolveInvoiceStatus(String status) {
        if (status == null || status.isBlank()) {
            return InvoiceStatus.COMPLETED;
        }
        try {
            return InvoiceStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return InvoiceStatus.COMPLETED;
        }
    }

    private String generateInvoiceNumber() {
        return "INV-" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    private InvoiceResponse mapToResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .id(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .buyerId(invoice.getBuyer().getId())
                .buyerName(invoice.getBuyerNameSnapshot())
                .buyerAddress(invoice.getBuyerAddressSnapshot())
                .buyerGstNumber(invoice.getBuyerGstNumberSnapshot())
                .buyerState(invoice.getBuyerStateSnapshot())
                .buyerStateCode(invoice.getBuyerStateCodeSnapshot())
                .buyerPhone(invoice.getBuyerPhoneSnapshot())
                .invoiceStatus(invoice.getInvoiceStatus())
                .subTotal(invoice.getSubTotal())
                .gstTotal(invoice.getGstTotal())
                .grandTotal(invoice.getGrandTotal())
                .paidAmount(invoice.getPaidAmount())
                .paymentStatus(invoice.getPaymentStatus())
                .createdAt(invoice.getCreatedAt())
                .items(invoice.getItems().stream()
                        .map(this::mapItemToResponse)
                        .collect(Collectors.toList()))
                .poNumber(invoice.getPoNumber())
                .poDate(invoice.getPoDate())
                .despatchThrough(invoice.getDespatchThrough())
                .vehicleNo(invoice.getVehicleNo())
                .build();
    }

    private InvoiceItemResponse mapItemToResponse(InvoiceItem item) {
        return InvoiceItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getBrand() + " " + item.getProduct().getName())
                .quantity(item.getQuantity())
                .unitPriceSnapshot(item.getUnitPriceSnapshot())
                .gstPercentageSnapshot(item.getGstPercentageSnapshot())
                .totalPrice(item.getTotalPrice())
                .productCode(item.getProduct().getProductCode())
                .hsnCode(item.getProduct().getHsnCode())
                .build();
    }
}
