package com.autoparts.orderManagement.service;

import com.autoparts.orderManagement.dto.CustomerRequest;
import com.autoparts.orderManagement.dto.CustomerResponse;
import com.autoparts.orderManagement.dto.PageResponse;
import com.autoparts.orderManagement.entity.Customer;
import com.autoparts.orderManagement.exception.BusinessRuleException;
import com.autoparts.orderManagement.exception.ResourceNotFoundException;
import com.autoparts.orderManagement.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customers;

    public PageResponse<CustomerResponse> search(String search, int page, int size) {
        return PageResponse.from(customers.search(search.trim(), PageRequest.of(page, size, Sort.by("name")))
                .map(CustomerResponse::from));
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (customers.existsByGstin(request.gstin())) {
            throw new BusinessRuleException("A customer with this GSTIN already exists");
        }
        return save(new Customer(), request);
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (customers.existsByGstinAndIdNot(request.gstin(), id)) {
            throw new BusinessRuleException("Another customer already uses this GSTIN");
        }
        return save(customer, request);
    }

    private CustomerResponse save(Customer customer, CustomerRequest request) {
        customer.setName(request.name().trim());
        customer.setGstin(request.gstin());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setAddress(request.address().trim());
        return CustomerResponse.from(customers.save(customer));
    }
}
