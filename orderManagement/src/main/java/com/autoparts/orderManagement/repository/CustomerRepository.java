package com.autoparts.orderManagement.repository;

import com.autoparts.orderManagement.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("select c from Customer c where lower(c.name) like lower(concat('%', :search, '%')) or lower(c.gstin) like lower(concat('%', :search, '%'))")
    Page<Customer> search(@Param("search") String search, Pageable pageable);

    boolean existsByGstin(String gstin);

    boolean existsByGstinAndIdNot(String gstin, Long id);
}
