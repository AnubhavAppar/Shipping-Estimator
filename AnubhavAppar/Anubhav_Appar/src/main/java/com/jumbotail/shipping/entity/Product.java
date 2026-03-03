package com.jumbotail.shipping.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product – a SKU listed by a Seller on the marketplace.
 *
 * Weight is stored in kg and used directly in shipping charge calculations.
 * Dimensions are stored in cm and are available for volumetric weight
 * calculations (a natural extension).
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @Column(nullable = false)
    private String name;

    private String description;
    private String category;

    @Column(unique = true)
    private String sku;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal sellingPrice;

    /** Actual weight in kilograms – drives transport cost */
    @Column(nullable = false)
    private Double weightKg;

    /** Physical dimensions in centimetres */
    private Double dimLengthCm;
    private Double dimWidthCm;
    private Double dimHeightCm;

    private Integer stockQty = 0;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
