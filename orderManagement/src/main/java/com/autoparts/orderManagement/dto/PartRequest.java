package com.autoparts.orderManagement.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PartRequest(
        @NotBlank @Size(max = 40) String partNumber,
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Pattern(regexp = "[0-9]{4,8}", message = "must be 4 to 8 digits") String hsnCode,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal unitPrice,
        @NotNull @DecimalMin("0") @DecimalMax("40") @Digits(integer = 2, fraction = 2) BigDecimal gstRate,
        @NotNull @Min(0) Integer reorderLevel) {
}
