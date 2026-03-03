package com.jumbotail.shipping.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Response body for both shipping charge endpoints.
 * The breakdown field gives a transparent view of how the charge was computed,
 * which is useful for the Kirana store owner to understand what they're paying.
 */
@Data
@Builder
public class ShippingChargeResponse {

    private double shippingCharge;
    private Breakdown breakdown;

    /** Optional – only populated in the full calculate endpoint */
    private NearestWarehouseResponse nearestWarehouse;

    /** Optional – only populated in the full calculate endpoint */
    private ProductSummary product;

    @Data
    @Builder
    public static class Breakdown {
        private double baseCharge;
        private double expressKgSurcharge;
        private double transportCharge;
        private double distanceKm;
        private String transportMode;
        private String deliverySpeed;
        private double weightKg;
    }

    @Data
    @Builder
    public static class ProductSummary {
        private Long id;
        private String name;
        private double weightKg;
    }
}
