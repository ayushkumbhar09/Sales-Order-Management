package com.autoparts.orderManagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Settings under "app" in application.yaml. */
@ConfigurationProperties(prefix = "app")
public record AppProperties(boolean seedDemoData, String adminPassword, Company company, Jwt jwt, Cors cors) {

    public record Company(String name, String gstin, String address) {
    }

    public record Jwt(String secret, long expiryMinutes) {
    }

    public record Cors(List<String> allowedOrigins) {
    }
}
