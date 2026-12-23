package com.autoparts.orderManagement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record OrderRequest(
        @NotNull Long customerId,
        @NotEmpty @Size(max = 50) List<@NotNull @Valid Item> items) {

    public record Item(@NotNull Long partId, @NotNull @Min(1) @Max(100000) Integer quantity) {
    }
}
