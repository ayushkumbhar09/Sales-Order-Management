package com.autoparts.orderManagement.service;

import com.autoparts.orderManagement.dto.DashboardResponse;
import com.autoparts.orderManagement.dto.OrderResponse;
import com.autoparts.orderManagement.dto.PartResponse;
import com.autoparts.orderManagement.entity.OrderStatus;
import com.autoparts.orderManagement.entity.Part;
import com.autoparts.orderManagement.repository.CustomerRepository;
import com.autoparts.orderManagement.repository.InvoiceRepository;
import com.autoparts.orderManagement.repository.PartRepository;
import com.autoparts.orderManagement.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private static final int MONTHS = 6;
    private static final int LIST_SIZE = 6;

    private final SalesOrderRepository orders;
    private final InvoiceRepository invoices;
    private final CustomerRepository customers;
    private final PartRepository parts;

    public DashboardResponse getDashboard() {
        Map<OrderStatus, Long> byStatus = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            byStatus.put(status, 0L);
        }
        orders.countByStatus().forEach(row -> byStatus.put(row.getStatus(), row.getTotal()));

        List<DashboardResponse.MonthlyRevenue> revenue = monthlyRevenue(YearMonth.from(LocalDate.now()));
        List<Part> lowStock = parts.findLowStock();
        List<OrderResponse> recent = orders
                .search("", PageRequest.of(0, LIST_SIZE, Sort.by(Sort.Direction.DESC, "orderDate", "id")))
                .map(OrderResponse::summary).getContent();

        return new DashboardResponse(
                revenue.get(revenue.size() - 1).amount(),
                byStatus.get(OrderStatus.CREATED) + byStatus.get(OrderStatus.CONFIRMED),
                customers.count(),
                lowStock.size(),
                byStatus,
                revenue,
                recent,
                lowStock.stream().limit(LIST_SIZE).map(PartResponse::from).toList());
    }

    /** One entry per month, including months with no invoices. */
    private List<DashboardResponse.MonthlyRevenue> monthlyRevenue(YearMonth current) {
        YearMonth first = current.minusMonths(MONTHS - 1);
        Map<YearMonth, BigDecimal> totals = new HashMap<>();
        invoices.monthlyTotals(first.atDay(1))
                .forEach(row -> totals.put(YearMonth.of(row.getInvoiceYear(), row.getInvoiceMonth()), row.getTotal()));

        List<DashboardResponse.MonthlyRevenue> result = new ArrayList<>();
        for (int i = 0; i < MONTHS; i++) {
            YearMonth month = first.plusMonths(i);
            result.add(new DashboardResponse.MonthlyRevenue(month.toString(), totals.getOrDefault(month, BigDecimal.ZERO)));
        }
        return result;
    }
}
