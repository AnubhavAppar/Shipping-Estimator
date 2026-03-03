package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.entity.Seller;
import com.jumbotail.shipping.entity.Warehouse;
import com.jumbotail.shipping.exception.AppException;
import com.jumbotail.shipping.repository.SellerRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import com.jumbotail.shipping.config.CacheConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * WarehouseService – finds the nearest active warehouse to a given seller.
 *
 * The result is cached per sellerId using Caffeine (see CacheConfig).
 * Cache key: sellerId. TTL: 5 minutes (configured in CacheConfig).
 */
@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final SellerRepository sellerRepository;
    private final WarehouseRepository warehouseRepository;
    private final DistanceService distanceService;

    /**
     * Finds and returns the nearest active warehouse for the given seller.
     *
     * @param sellerId ID of the seller dropping off products
     * @return NearestWarehouseResponse with warehouse details and distance
     * @throws AppException if seller not found or no active warehouses exist
     */
    @Cacheable(value = CacheConfig.NEAREST_WAREHOUSE, key = "#sellerId")
    @SuppressWarnings("null")
    public NearestWarehouseResponse getNearestWarehouse(Long sellerId) {
        // 1. Validate seller exists
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> AppException.notFound("Seller with ID " + sellerId + " not found"));

        // 2. Load all active warehouses
        List<Warehouse> activeWarehouses = warehouseRepository.findByIsActiveTrue();
        if (activeWarehouses.isEmpty()) {
            throw AppException.serviceUnavailable("No active warehouses are currently available");
        }

        // 3. Find nearest by distance (linear scan – fast enough for a small warehouse
        // list)
        Warehouse nearest = activeWarehouses.stream()
                .min(Comparator.comparingDouble(wh -> distanceService.getDistanceKm(seller.getLat(), seller.getLng(),
                        wh.getLat(), wh.getLng())))
                .orElseThrow(); // cannot be empty after the check above

        double distanceKm = distanceService.getDistanceKm(
                seller.getLat(), seller.getLng(), nearest.getLat(), nearest.getLng());

        return NearestWarehouseResponse.builder()
                .warehouseId(nearest.getId())
                .warehouseName(nearest.getName())
                .warehouseLocation(
                        NearestWarehouseResponse.LocationDto.builder()
                                .lat(nearest.getLat())
                                .lng(nearest.getLng())
                                .build())
                .city(nearest.getCity())
                .state(nearest.getState())
                .distanceFromSellerKm(distanceKm)
                .build();
    }
}
