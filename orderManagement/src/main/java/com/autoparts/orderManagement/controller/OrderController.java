package com.autoparts.orderManagement.controller;

import com.autoparts.orderManagement.dto.InvoiceResponse;
import com.autoparts.orderManagement.dto.OrderRequest;
import com.autoparts.orderManagement.dto.OrderResponse;
import com.autoparts.orderManagement.dto.PageResponse;
import com.autoparts.orderManagement.service.InvoiceService;
import com.autoparts.orderManagement.service.OrderService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final InvoiceService invoiceService;

    @GetMapping
    public PageResponse<OrderResponse> search(@RequestParam(defaultValue = "") String search,
                                    @RequestParam(defaultValue = "0") @Min(0) int page,
                                    @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return orderService.search(search, page, size);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orderService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody OrderRequest request, Principal principal) {
        return orderService.create(request, LocalDate.now(), principal.getName());
    }

    @PostMapping("/{id}/confirm")
    public OrderResponse confirm(@PathVariable Long id, Principal principal) {
        return orderService.confirm(id, principal.getName());
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id, Principal principal) {
        return orderService.cancel(id, principal.getName());
    }

    @PostMapping("/{id}/invoice")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse createInvoice(@PathVariable Long id) {
        return invoiceService.createFromOrder(id, LocalDate.now());
    }
}
