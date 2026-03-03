package com.jumbotail.shipping.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * CacheConfig – defines per-region Caffeine caches with independent TTLs.
 *
 * Design note: Using SimpleCacheManager + explicit CaffeineCache instances
 * lets each cache region have its own expiry policy, unlike the single-spec
 * approach in application.properties.
 */
@Configuration
public class CacheConfig {

    /** Cache name constants – used in @Cacheable annotations. */
    public static final String NEAREST_WAREHOUSE = "nearestWarehouse";
    public static final String SHIPPING_CHARGE = "shippingCharge";

    @Bean
    @SuppressWarnings({ "null" })
    public CacheManager cacheManager() {
        // nearestWarehouse: stable data, cache for 5 minutes
        CaffeineCache warehouseCache = new CaffeineCache(
                NEAREST_WAREHOUSE,
                Caffeine.newBuilder()
                        .maximumSize(500)
                        .expireAfterWrite(5, TimeUnit.MINUTES)
                        .recordStats()
                        .build());

        // shippingCharge: more dynamic (prices could change), cache for 2 minutes
        CaffeineCache shippingCache = new CaffeineCache(
                SHIPPING_CHARGE,
                Caffeine.newBuilder()
                        .maximumSize(1000)
                        .expireAfterWrite(2, TimeUnit.MINUTES)
                        .recordStats()
                        .build());

        SimpleCacheManager manager = new SimpleCacheManager();
        manager.setCaches(List.of(warehouseCache, shippingCache));
        return manager;
    }
}
