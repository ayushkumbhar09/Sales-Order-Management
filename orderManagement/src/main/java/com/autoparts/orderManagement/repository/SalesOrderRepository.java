package com.autoparts.orderManagement.repository;

import com.autoparts.orderManagement.entity.SalesOrder;
import com.autoparts.orderManagement.entity.OrderStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    @EntityGraph(attributePaths = "customer")
    @Query("select o from SalesOrder o where lower(o.orderNumber) like lower(concat('%', :search, '%')) or lower(o.customer.name) like lower(concat('%', :search, '%'))")
    Page<SalesOrder> search(@Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "items", "items.part"})
    Optional<SalesOrder> findWithItemsById(Long id);

    @Query("select o.status as status, count(o) as total from SalesOrder o group by o.status")
    List<StatusCount> countByStatus();

    interface StatusCount {
        OrderStatus getStatus();

        Long getTotal();
    }
}
