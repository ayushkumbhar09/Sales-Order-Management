package com.autoparts.orderManagement.dto;

import jakarta.validation.constraints.*;

public record CustomerRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Pattern(regexp = "[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]", message = "must be a valid 15-character GSTIN") String gstin,
        @Email @Size(max = 150) String email,
        @Size(max = 20) String phone,
        @NotBlank @Size(max = 300) String address) {
}
