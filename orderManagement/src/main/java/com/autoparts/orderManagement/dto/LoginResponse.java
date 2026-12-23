package com.autoparts.orderManagement.dto;

public record LoginResponse(String token, String username, String fullName, String role) {
}
