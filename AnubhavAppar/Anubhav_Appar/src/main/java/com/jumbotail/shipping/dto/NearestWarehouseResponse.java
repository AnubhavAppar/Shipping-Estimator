package com.jumbotail.shipping.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

/**
 * Response body for GET /api/v1/warehouse/nearest
 */
@Data
@Builder
public class NearestWarehouseResponse {

    private Long warehouseId;
    private String warehouseName;
    private LocationDto warehouseLocation;
    private String city;
    private String state;
    private double distanceFromSellerKm;

    @Data
    @Builder
    public static class LocationDto {
        private double lat;

        @JsonProperty("long")
        private double lng;
    }
}
