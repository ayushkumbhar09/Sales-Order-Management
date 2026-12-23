package com.autoparts.orderManagement.dto;

import com.autoparts.orderManagement.entity.OrderStatus;
import com.autoparts.orderManagement.entity.SalesOrder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** items is null in list results and filled in for a single order. */
public record OrderResponse(Long id, String orderNumber, LocalDate orderDate, String customerName, OrderStatus status,
                            BigDecimal totalAmount, String createdBy, List<Item> items) {

    public record Item(String partNumber, String partName, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    }

    public static OrderResponse summary(SalesOrder o) {
        return build(o, null);
    }

    public static OrderResponse detail(SalesOrder o) {
        List<Item> items = o.getItems().stream()
                .map(i -> new Item(i.getPart().getPartNumber(), i.getPart().getName(), i.getQuantity(),
                        i.getUnitPrice(), i.getLineTotal()))
                .toList();
        return build(o, items);
    }

    private static OrderResponse build(SalesOrder o, List<Item> items) {
        return new OrderResponse(o.getId(), o.getOrderNumber(), o.getOrderDate(), o.getCustomer().getName(),
                o.getStatus(), o.getTotalAmount(), o.getCreatedBy(), items);
    }
}
