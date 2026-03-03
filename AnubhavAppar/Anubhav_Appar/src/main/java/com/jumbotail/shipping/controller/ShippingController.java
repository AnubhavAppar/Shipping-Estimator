package com.jumbotail.shipping.controller;

import com.jumbotail.shipping.dto.ShippingCalculateRequest;
import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.enums.DeliverySpeed;
import com.jumbotail.shipping.service.ShippingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * ShippingController – exposes two shipping charge APIs:
 *
 *   GET  /api/v1/shipping-charge             – warehouse-to-customer charge
 *   POST /api/v1/shipping-charge/calculate   – full seller-to-customer chain
 */
@RestController
@RequestMapping("/api/v1/shipping-charge")
@RequiredArgsConstructor
public class ShippingController {

    private final ShippingService shippingService;

    /**
     * GET /api/v1/shipping-charge
     *
     * Calculates the shipping charge for an already-known warehouse → customer pair.
     *
     * @param warehouseId   source warehouse ID (required)
     * @param customerId    destination Kirana store ID (required)
     * @param productId     product being shipped – used to get its weight (required)
     * @param deliverySpeed STANDARD or EXPRESS (default: STANDARD)
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getShippingCharge(
            @RequestParam Long warehouseId,
            @RequestParam Long customerId,
            @RequestParam Long productId,
            @RequestParam(defaultValue = "STANDARD") DeliverySpeed deliverySpeed) {

        ShippingChargeResponse data =
            shippingService.calculateFromWarehouse(warehouseId, customerId, productId, deliverySpeed);

        return ResponseEntity.ok(Map.of("success", true, "data", data));
    }

    /**
     * POST /api/v1/shipping-charge/calculate
     *
     * Full end-to-end charge: determines nearest warehouse for seller, then
     * calculates charge from that warehouse to the customer.
     *
     * Request body: { sellerId, customerId, productId, deliverySpeed }
     */
    @PostMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculateShippingCharge(
            @Valid @RequestBody ShippingCalculateRequest request) {

        ShippingChargeResponse data = shippingService.calculateForSellerAndCustomer(
            request.getSellerId(),
            request.getCustomerId(),
            request.getProductId(),
            request.getDeliverySpeed()
        );

        return ResponseEntity.ok(Map.of("success", true, "data", data));
    }
}
