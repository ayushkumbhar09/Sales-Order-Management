package com.autoparts.orderManagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "Part")
@Getter
@Setter
@NoArgsConstructor
public class Part {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String partNumber;
    private String name;
    private String hsnCode;
    private BigDecimal unitPrice;
    private BigDecimal gstRate;
    private int stockQuantity;
    private int reorderLevel;

    /** Optimistic lock: two people cannot sell the same stock at once. */
    @Version
    private Long version;
}
