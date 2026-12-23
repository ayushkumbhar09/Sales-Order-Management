package com.autoparts.orderManagement.controller;

import com.autoparts.orderManagement.dto.PageResponse;
import com.autoparts.orderManagement.dto.PartRequest;
import com.autoparts.orderManagement.dto.PartResponse;
import com.autoparts.orderManagement.dto.StockAdjustmentRequest;
import com.autoparts.orderManagement.service.PartService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartController {

    private final PartService partService;

    @GetMapping
    public PageResponse<PartResponse> search(@RequestParam(defaultValue = "") String search,
                                    @RequestParam(defaultValue = "0") @Min(0) int page,
                                    @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return partService.search(search, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartResponse create(@Valid @RequestBody PartRequest request) {
        return partService.create(request);
    }

    @PutMapping("/{id}")
    public PartResponse update(@PathVariable Long id, @Valid @RequestBody PartRequest request) {
        return partService.update(id, request);
    }

    @PostMapping("/{id}/stock")
    public PartResponse adjustStock(@PathVariable Long id, @Valid @RequestBody StockAdjustmentRequest request,
                                    Principal principal) {
        return partService.adjustStock(id, request, principal.getName());
    }
}
