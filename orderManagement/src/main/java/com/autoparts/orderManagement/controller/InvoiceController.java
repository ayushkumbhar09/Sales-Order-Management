package com.autoparts.orderManagement.controller;

import com.autoparts.orderManagement.dto.InvoiceResponse;
import com.autoparts.orderManagement.dto.PageResponse;
import com.autoparts.orderManagement.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    public PageResponse<InvoiceResponse> search(@RequestParam(defaultValue = "") String search,
                                    @RequestParam(defaultValue = "0") @Min(0) int page,
                                    @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return invoiceService.search(search, page, size);
    }

    @GetMapping("/{id}")
    public InvoiceResponse get(@PathVariable Long id) {
        return invoiceService.get(id);
    }
}
