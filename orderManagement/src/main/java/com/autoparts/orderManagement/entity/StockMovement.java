package com.autoparts.orderManagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "StockMovement")
@Getter
@Setter
@NoArgsConstructor
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partId")
    private Part part;

    private int quantityChange;
    private String reason;
    private String createdBy;
    private LocalDateTime createdAt;

    public StockMovement(Part part, int quantityChange, String reason, String createdBy) {
        this.part = part;
        this.quantityChange = quantityChange;
        this.reason = reason;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
    }
}
