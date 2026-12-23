package com.autoparts.orderManagement.repository;

import com.autoparts.orderManagement.entity.Invoice;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @EntityGraph(attributePaths = "salesOrder")
    @Query("select i from Invoice i where lower(i.invoiceNumber) like lower(concat('%', :search, '%')) or lower(i.customerName) like lower(concat('%', :search, '%'))")
    Page<Invoice> search(@Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths = {"salesOrder", "items"})
    Optional<Invoice> findWithItemsById(Long id);

    @Query("select year(i.invoiceDate) as invoiceYear, month(i.invoiceDate) as invoiceMonth, sum(i.totalAmount) as total from Invoice i where i.invoiceDate >= :fromDate group by year(i.invoiceDate), month(i.invoiceDate)")
    List<MonthlyTotal> monthlyTotals(@Param("fromDate") LocalDate fromDate);

    interface MonthlyTotal {
        Integer getInvoiceYear();

        Integer getInvoiceMonth();

        BigDecimal getTotal();
    }
}
