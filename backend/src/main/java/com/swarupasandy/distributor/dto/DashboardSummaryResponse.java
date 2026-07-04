package com.swarupasandy.distributor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardSummaryResponse {
    private long totalBuyers;
    private long outstandingInvoices;
    private long lowStockCount;
    private BigDecimal totalPendingAmount;
    private BigDecimal totalSalesThisMonth;
    private List<Map<String, Object>> monthlySales;
    private List<Map<String, Object>> dailySales;
    private List<InvoiceResponse> recentInvoices;
}
