package com.jumbotail.shipping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Entry point for the Jumbotail Shipping Estimator.
 *
 * @EnableCaching activates Spring's Caffeine-backed annotation-driven cache
 * (see CacheConfig for TTL customisation per cache region).
 */
@SpringBootApplication
@EnableCaching
public class ShippingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShippingApplication.class, args);
    }
}
