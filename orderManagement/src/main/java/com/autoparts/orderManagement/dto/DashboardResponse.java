package com.autoparts.orderManagement.dto;

import com.autoparts.orderManagement.entity.OrderStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResponse(BigDecimal revenueThisMonth, long openOrders, long totalCustomers, long lowStockCount,
                                Map<OrderStatus, Long> ordersByStatus, List<MonthlyRevenue> monthlyRevenue,
                                List<OrderResponse> recentOrders, List<PartResponse> lowStockParts) {

    /** month is in yyyy-MM form. */
    public record MonthlyRevenue(String month, BigDecimal amount) {
    }
}
