package com.jumbotail.shipping.dto;

import com.jumbotail.shipping.enums.DeliverySpeed;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request body for POST /api/v1/shipping-charge/calculate
 */
@Data
public class ShippingCalculateRequest {

    @NotNull(message = "sellerId is required")
    private Long sellerId;

    @NotNull(message = "customerId is required")
    private Long customerId;

    @NotNull(message = "productId is required")
    private Long productId;

    @NotNull(message = "deliverySpeed is required (STANDARD or EXPRESS)")
    private DeliverySpeed deliverySpeed;
}
