package com.autoparts.orderManagement.repository;

import com.autoparts.orderManagement.entity.Part;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartRepository extends JpaRepository<Part, Long> {

    @Query("select p from Part p where lower(p.name) like lower(concat('%', :search, '%')) or lower(p.partNumber) like lower(concat('%', :search, '%'))")
    Page<Part> search(@Param("search") String search, Pageable pageable);

    @Query("select p from Part p where p.stockQuantity <= p.reorderLevel order by p.stockQuantity")
    List<Part> findLowStock();

    boolean existsByPartNumber(String partNumber);

    boolean existsByPartNumberAndIdNot(String partNumber, Long id);
}
