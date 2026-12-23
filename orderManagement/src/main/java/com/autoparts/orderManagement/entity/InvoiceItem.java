package com.autoparts.orderManagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "InvoiceItem")
@Getter
@Setter
@NoArgsConstructor
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoiceId")
    private Invoice invoice;

    private String partNumber;
    private String partName;
    private String hsnCode;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal gstRate;
    private BigDecimal taxableAmount;
    private BigDecimal taxAmount;
}
