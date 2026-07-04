package com.swarupasandy.distributor.services;

import com.swarupasandy.distributor.dto.DashboardSummaryResponse;
import com.swarupasandy.distributor.entities.PaymentStatus;
import com.swarupasandy.distributor.repositories.BuyerRepository;
import com.swarupasandy.distributor.repositories.InventoryRepository;
import com.swarupasandy.distributor.repositories.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final BuyerRepository buyerRepository;
    private final InvoiceRepository invoiceRepository;
    private final InventoryRepository inventoryRepository;
    private final InvoiceService invoiceService;

    public DashboardSummaryResponse getDashboardSummary() {
        long totalBuyers = buyerRepository.countByIsDeletedFalse();
        BigDecimal totalPendingAmount = buyerRepository.sumPendingAmount();
        long outstandingInvoices = invoiceRepository.countByPaymentStatusNot(PaymentStatus.PAID);

        YearMonth currentMonth = YearMonth.now();
        LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime monthEnd = currentMonth.plusMonths(1).atDay(1).atStartOfDay();
        BigDecimal totalSalesThisMonth = invoiceRepository.sumGrandTotalBetween(monthStart, monthEnd);

        long lowStockCount = inventoryRepository.countByCurrentStockLessThanLowStockThreshold();

        List<Map<String, Object>> monthlySales = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");
        
        for (int i = 5; i >= 0; i--) {
            YearMonth targetMonth = currentMonth.minusMonths(i);
            LocalDateTime start = targetMonth.atDay(1).atStartOfDay();
            LocalDateTime end = targetMonth.plusMonths(1).atDay(1).atStartOfDay();
            BigDecimal totalSales = invoiceRepository.sumGrandTotalBetween(start, end);
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("name", targetMonth.format(formatter));
            monthData.put("total", totalSales != null ? totalSales : BigDecimal.ZERO);
            monthlySales.add(monthData);
        }

        List<Map<String, Object>> dailySales = new ArrayList<>();
        int daysInMonth = currentMonth.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDateTime startOfDay = currentMonth.atDay(day).atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);
            
            BigDecimal totalSales = invoiceRepository.sumGrandTotalBetween(startOfDay, endOfDay);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("name", String.valueOf(day));
            dayData.put("total", totalSales != null ? totalSales : BigDecimal.ZERO);
            dailySales.add(dayData);
        }

        return DashboardSummaryResponse.builder()
                .totalBuyers(totalBuyers)
                .outstandingInvoices(outstandingInvoices)
                .lowStockCount(lowStockCount)
                .totalPendingAmount(totalPendingAmount)
                .totalSalesThisMonth(totalSalesThisMonth != null ? totalSalesThisMonth : BigDecimal.ZERO)
                .monthlySales(monthlySales)
                .dailySales(dailySales)
                .recentInvoices(invoiceService.getRecentInvoices(5))
                .build();
    }
}
