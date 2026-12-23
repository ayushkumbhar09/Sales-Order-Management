package com.autoparts.orderManagement.service;

import com.autoparts.orderManagement.dto.OrderRequest;
import com.autoparts.orderManagement.dto.OrderResponse;
import com.autoparts.orderManagement.dto.PageResponse;
import com.autoparts.orderManagement.entity.OrderStatus;
import com.autoparts.orderManagement.entity.Part;
import com.autoparts.orderManagement.entity.SalesOrder;
import com.autoparts.orderManagement.entity.SalesOrderItem;
import com.autoparts.orderManagement.exception.BusinessRuleException;
import com.autoparts.orderManagement.exception.ResourceNotFoundException;
import com.autoparts.orderManagement.repository.CustomerRepository;
import com.autoparts.orderManagement.repository.PartRepository;
import com.autoparts.orderManagement.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final SalesOrderRepository orders;
    private final CustomerRepository customers;
    private final PartRepository parts;
    private final PartService partService;

    public PageResponse<OrderResponse> search(String search, int page, int size) {
        return PageResponse.from(orders.search(search.trim(), PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")))
                .map(OrderResponse::summary));
    }

    public OrderResponse get(Long id) {
        return OrderResponse.detail(find(id));
    }

    @Transactional
    public OrderResponse create(OrderRequest request, LocalDate orderDate, String username) {
        SalesOrder order = new SalesOrder();
        order.setCustomer(customers.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found")));
        order.setOrderDate(orderDate);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedBy(username);

        BigDecimal total = BigDecimal.ZERO;
        Set<Long> usedParts = new HashSet<>();
        for (OrderRequest.Item line : request.items()) {
            if (!usedParts.add(line.partId())) {
                throw new BusinessRuleException("The same part is listed twice. Use one line with the full quantity.");
            }
            Part part = parts.findById(line.partId())
                    .orElseThrow(() -> new ResourceNotFoundException("Part not found"));
            // The price always comes from the database, never from the browser.
            SalesOrderItem item = new SalesOrderItem();
            item.setPart(part);
            item.setQuantity(line.quantity());
            item.setUnitPrice(part.getUnitPrice());
            item.setLineTotal(part.getUnitPrice().multiply(BigDecimal.valueOf(line.quantity())));
            order.addItem(item);
            total = total.add(item.getLineTotal());
        }
        order.setTotalAmount(total);
        orders.save(order);
        order.setOrderNumber(String.format("SO-%05d", order.getId()));
        return OrderResponse.detail(order);
    }

    @Transactional
    public OrderResponse confirm(Long id, String username) {
        SalesOrder order = find(id);
        requireStatus(order, OrderStatus.CREATED, "confirmed");
        for (SalesOrderItem item : order.getItems()) {
            partService.changeStock(item.getPart(), -item.getQuantity(), "Sold on " + order.getOrderNumber(), username);
        }
        order.setStatus(OrderStatus.CONFIRMED);
        return OrderResponse.detail(order);
    }

    @Transactional
    public OrderResponse cancel(Long id, String username) {
        SalesOrder order = find(id);
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            for (SalesOrderItem item : order.getItems()) {
                partService.changeStock(item.getPart(), item.getQuantity(), "Cancelled " + order.getOrderNumber(), username);
            }
        } else {
            requireStatus(order, OrderStatus.CREATED, "cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.detail(order);
    }

    private SalesOrder find(Long id) {
        return orders.findWithItemsById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    private void requireStatus(SalesOrder order, OrderStatus expected, String action) {
        if (order.getStatus() != expected) {
            throw new BusinessRuleException("An order that is " + order.getStatus() + " cannot be " + action);
        }
    }
}
