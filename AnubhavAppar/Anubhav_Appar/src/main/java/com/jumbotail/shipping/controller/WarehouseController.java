package com.jumbotail.shipping.controller;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * WarehouseController – exposes the nearest-warehouse lookup API.
 *
 * Controllers are intentionally thin: they handle HTTP concerns (parsing,
 * validation, response wrapping) and delegate all business logic to the
 * Service Layer.
 */
@RestController
@RequestMapping("/api/v1/warehouse")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    /**
     * GET /api/v1/warehouse/nearest?sellerId={id}
     *
     * Returns the nearest active warehouse for the given seller.
     * The productId param is accepted but reserved for future use
     * (e.g., routing temperature-sensitive products to cold-storage warehouses).
     *
     * @param sellerId  ID of the seller dropping off the product (required)
     * @param productId ID of the product (optional, for future routing logic)
     */
    @GetMapping("/nearest")
    public ResponseEntity<Map<String, Object>> getNearestWarehouse(
            @RequestParam Long sellerId,
            @RequestParam(required = false) Long productId) {

        NearestWarehouseResponse data = warehouseService.getNearestWarehouse(sellerId);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "data",    data
        ));
    }
}
