package com.autoparts.orderManagement.service;

import com.autoparts.orderManagement.dto.PageResponse;
import com.autoparts.orderManagement.dto.PartRequest;
import com.autoparts.orderManagement.dto.PartResponse;
import com.autoparts.orderManagement.dto.StockAdjustmentRequest;
import com.autoparts.orderManagement.entity.Part;
import com.autoparts.orderManagement.entity.StockMovement;
import com.autoparts.orderManagement.exception.BusinessRuleException;
import com.autoparts.orderManagement.exception.ResourceNotFoundException;
import com.autoparts.orderManagement.repository.PartRepository;
import com.autoparts.orderManagement.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PartService {

    private final PartRepository parts;
    private final StockMovementRepository stockMovements;

    public PageResponse<PartResponse> search(String search, int page, int size) {
        return PageResponse.from(parts.search(search.trim(), PageRequest.of(page, size, Sort.by("partNumber")))
                .map(PartResponse::from));
    }

    @Transactional
    public PartResponse create(PartRequest request) {
        if (parts.existsByPartNumber(request.partNumber().trim())) {
            throw new BusinessRuleException("A part with this part number already exists");
        }
        return save(new Part(), request);
    }

    @Transactional
    public PartResponse update(Long id, PartRequest request) {
        Part part = find(id);
        if (parts.existsByPartNumberAndIdNot(request.partNumber().trim(), id)) {
            throw new BusinessRuleException("Another part already uses this part number");
        }
        return save(part, request);
    }

    @Transactional
    public PartResponse adjustStock(Long id, StockAdjustmentRequest request, String username) {
        Part part = find(id);
        changeStock(part, request.quantityChange(), request.reason().trim(), username);
        return PartResponse.from(part);
    }

    /** The only place stock changes, so every change is checked and recorded in StockMovement. */
    @Transactional
    public void changeStock(Part part, int quantityChange, String reason, String username) {
        int newQuantity = part.getStockQuantity() + quantityChange;
        if (newQuantity < 0) {
            throw new BusinessRuleException("Not enough stock for " + part.getPartNumber() + ". Available: "
                    + part.getStockQuantity() + ", needed: " + -quantityChange);
        }
        part.setStockQuantity(newQuantity);
        stockMovements.save(new StockMovement(part, quantityChange, reason, username));
    }

    private Part find(Long id) {
        return parts.findById(id).orElseThrow(() -> new ResourceNotFoundException("Part not found"));
    }

    private PartResponse save(Part part, PartRequest request) {
        part.setPartNumber(request.partNumber().trim());
        part.setName(request.name().trim());
        part.setHsnCode(request.hsnCode());
        part.setUnitPrice(request.unitPrice());
        part.setGstRate(request.gstRate());
        part.setReorderLevel(request.reorderLevel());
        return PartResponse.from(parts.save(part));
    }
}
