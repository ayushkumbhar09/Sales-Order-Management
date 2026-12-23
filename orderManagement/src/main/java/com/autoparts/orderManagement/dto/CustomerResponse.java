package com.autoparts.orderManagement.dto;

import com.autoparts.orderManagement.entity.Customer;

public record CustomerResponse(Long id, String name, String gstin, String email, String phone, String address) {

    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getGstin(), c.getEmail(), c.getPhone(), c.getAddress());
    }
}
