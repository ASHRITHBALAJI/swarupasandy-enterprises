package com.swarupasandy.distributor.controllers;

import com.swarupasandy.distributor.services.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/sales/excel")
    public ResponseEntity<byte[]> getSalesExcel() {
        ByteArrayOutputStream stream = reportService.generateSalesExcel();
        return createResponse(stream, "sales-report.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @GetMapping("/sales/pdf")
    public ResponseEntity<byte[]> getSalesPdf() {
        ByteArrayOutputStream stream = reportService.generateSalesPdf();
        return createResponse(stream, "sales-report.pdf", MediaType.APPLICATION_PDF_VALUE);
    }

    @GetMapping("/inventory/pdf")
    public ResponseEntity<byte[]> getInventoryPdf() {
        ByteArrayOutputStream stream = reportService.generateInventoryPdf();
        return createResponse(stream, "inventory-report.pdf", MediaType.APPLICATION_PDF_VALUE);
    }

    @GetMapping("/buyers/pdf")
    public ResponseEntity<byte[]> getBuyersPdf() {
        ByteArrayOutputStream stream = reportService.generateBuyersPdf();
        return createResponse(stream, "buyers-report.pdf", MediaType.APPLICATION_PDF_VALUE);
    }

    private ResponseEntity<byte[]> createResponse(ByteArrayOutputStream stream, String filename, String contentType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDispositionFormData("attachment", filename);
        headers.setContentLength(stream.size());

        return ResponseEntity.ok()
                .headers(headers)
                .body(stream.toByteArray());
    }
}
