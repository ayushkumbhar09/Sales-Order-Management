package com.autoparts.orderManagement.dto;

import com.autoparts.orderManagement.entity.Part;

import java.math.BigDecimal;

public record PartResponse(Long id, String partNumber, String name, String hsnCode, BigDecimal unitPrice,
                           BigDecimal gstRate, int stockQuantity, int reorderLevel) {

    public static PartResponse from(Part p) {
        return new PartResponse(p.getId(), p.getPartNumber(), p.getName(), p.getHsnCode(), p.getUnitPrice(),
                p.getGstRate(), p.getStockQuantity(), p.getReorderLevel());
    }
}
