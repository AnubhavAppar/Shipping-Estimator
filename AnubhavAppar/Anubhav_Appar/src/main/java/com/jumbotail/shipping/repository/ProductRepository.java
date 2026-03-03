package com.jumbotail.shipping.repository;

import com.jumbotail.shipping.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Finds a product by its ID and ensures it belongs to the given seller.
     * This prevents one seller from referencing another seller's products.
     */
    Optional<Product> findByIdAndSellerId(Long productId, Long sellerId);
}
