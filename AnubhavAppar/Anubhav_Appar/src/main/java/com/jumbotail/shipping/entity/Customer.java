package com.jumbotail.shipping.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Customer – a Kirana store that orders products through the marketplace.
 *
 * Enriched beyond the spec: address fields (city, state, pincode) are included
 * for a realistic entity, taking inspiration from how Flipkart/Amazon model
 * delivery addresses.
 */
@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    private String email;

    private String address;
    private String city;
    private String state;
    private String pincode;

    /** Latitude of the store location – used for distance calculation */
    @Column(nullable = false)
    private Double lat;

    /** Longitude of the store location */
    @Column(nullable = false)
    private Double lng;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
