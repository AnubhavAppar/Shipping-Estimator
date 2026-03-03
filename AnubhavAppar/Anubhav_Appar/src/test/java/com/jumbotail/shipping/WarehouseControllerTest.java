package com.jumbotail.shipping;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.exception.AppException;
import com.jumbotail.shipping.service.WarehouseService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * WarehouseControllerTest – slice tests for the warehouse API layer.
 *
 * Uses @SpringBootTest + MockMvc so the full Spring context is loaded but
 * the service layer is mocked, giving fast, deterministic tests.
 * The "test" profile swaps PostgreSQL for an H2 in-memory DB.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WarehouseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WarehouseService warehouseService;

    private final NearestWarehouseResponse sampleResponse = NearestWarehouseResponse.builder()
        .warehouseId(1L)
        .warehouseName("BLR_Warehouse")
        .warehouseLocation(NearestWarehouseResponse.LocationDto.builder()
            .lat(12.99999).lng(37.923273).build())
        .city("Bangalore")
        .state("Karnataka")
        .distanceFromSellerKm(450.5)
        .build();

    @Test
    @DisplayName("GET /nearest – valid sellerId returns 200 with warehouse data")
    void getNearestWarehouse_success() throws Exception {
        when(warehouseService.getNearestWarehouse(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/warehouse/nearest").param("sellerId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.warehouseId").value(1))
            .andExpect(jsonPath("$.data.warehouseName").value("BLR_Warehouse"))
            .andExpect(jsonPath("$.data.warehouseLocation.lat").value(12.99999))
            .andExpect(jsonPath("$.data.distanceFromSellerKm").value(450.5));
    }

    @Test
    @DisplayName("GET /nearest – missing sellerId returns 400")
    void getNearestWarehouse_missingSellerId() throws Exception {
        mockMvc.perform(get("/api/v1/warehouse/nearest"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /nearest – non-existent seller returns 404")
    void getNearestWarehouse_sellerNotFound() throws Exception {
        when(warehouseService.getNearestWarehouse(99999L))
            .thenThrow(AppException.notFound("Seller with ID 99999 not found"));

        mockMvc.perform(get("/api/v1/warehouse/nearest").param("sellerId", "99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error").value("Seller with ID 99999 not found"));
    }

    @Test
    @DisplayName("GET /nearest – no active warehouses returns 503")
    void getNearestWarehouse_noWarehouses() throws Exception {
        when(warehouseService.getNearestWarehouse(1L))
            .thenThrow(AppException.serviceUnavailable("No active warehouses are currently available"));

        mockMvc.perform(get("/api/v1/warehouse/nearest").param("sellerId", "1"))
            .andExpect(status().isServiceUnavailable());
    }

    @Test
    @DisplayName("GET /nearest – productId is optional and accepted")
    void getNearestWarehouse_withOptionalProductId() throws Exception {
        when(warehouseService.getNearestWarehouse(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/warehouse/nearest")
                .param("sellerId", "1")
                .param("productId", "3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }
}
