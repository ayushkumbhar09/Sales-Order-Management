package com.autoparts.orderManagement.dto;

import jakarta.validation.constraints.*;

/** quantityChange is positive for stock received and negative for stock removed. */
public record StockAdjustmentRequest(
        @NotNull @Min(-100000) @Max(100000) Integer quantityChange,
        @NotBlank @Size(max = 200) String reason) {
}
