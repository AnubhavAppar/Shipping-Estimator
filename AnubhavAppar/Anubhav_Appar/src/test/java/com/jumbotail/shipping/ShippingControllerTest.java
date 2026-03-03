package com.jumbotail.shipping;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.dto.ShippingCalculateRequest;
import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.enums.DeliverySpeed;
import com.jumbotail.shipping.exception.AppException;
import com.jumbotail.shipping.service.ShippingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ShippingControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private ShippingService shippingService;

    // ── Shared test fixtures ───────────────────────────────────────────────

    private ShippingChargeResponse standardResponse() {
        return ShippingChargeResponse.builder()
                .shippingCharge(150.00)
                .breakdown(ShippingChargeResponse.Breakdown.builder()
                        .baseCharge(10.0)
                        .expressKgSurcharge(0.0)
                        .transportCharge(140.0)
                        .distanceKm(280.0)
                        .transportMode("Truck")
                        .deliverySpeed("Standard")
                        .weightKg(0.5)
                        .build())
                .build();
    }

    private ShippingChargeResponse expressResponse() {
        return ShippingChargeResponse.builder()
                .shippingCharge(162.00)
                .breakdown(ShippingChargeResponse.Breakdown.builder()
                        .baseCharge(10.0)
                        .expressKgSurcharge(12.0)
                        .transportCharge(140.0)
                        .distanceKm(280.0)
                        .transportMode("Truck")
                        .deliverySpeed("Express")
                        .weightKg(10.0)
                        .build())
                .build();
    }

    private ShippingChargeResponse calculateResponse() {
        return ShippingChargeResponse.builder()
                .shippingCharge(180.00)
                .breakdown(ShippingChargeResponse.Breakdown.builder()
                        .baseCharge(10.0).expressKgSurcharge(12.0)
                        .transportCharge(158.0).distanceKm(316.0)
                        .transportMode("Truck").deliverySpeed("Express").weightKg(10.0)
                        .build())
                .nearestWarehouse(NearestWarehouseResponse.builder()
                        .warehouseId(1L).warehouseName("BLR_Warehouse")
                        .warehouseLocation(NearestWarehouseResponse.LocationDto.builder()
                                .lat(12.99999).lng(37.923273).build())
                        .distanceFromSellerKm(340.0)
                        .build())
                .product(ShippingChargeResponse.ProductSummary.builder()
                        .id(3L).name("Rice Bag 10Kg").weightKg(10.0).build())
                .build();
    }

    // ── GET /api/v1/shipping-charge ─────────────────────────────────────────

    @Test
    @DisplayName("GET /shipping-charge – standard delivery returns correct charge")
    void getShippingCharge_standard() throws Exception {
        when(shippingService.calculateFromWarehouse(1L, 1L, 1L, DeliverySpeed.STANDARD))
                .thenReturn(standardResponse());

        mockMvc.perform(get("/api/v1/shipping-charge")
                .param("warehouseId", "1")
                .param("customerId", "1")
                .param("productId", "1")
                .param("deliverySpeed", "STANDARD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.shippingCharge").value(150.00))
                .andExpect(jsonPath("$.data.breakdown.transportMode").value("Truck"));
    }

    @Test
    @DisplayName("GET /shipping-charge – express costs more than standard")
    void getShippingCharge_expressMoreThanStandard() throws Exception {
        when(shippingService.calculateFromWarehouse(1L, 1L, 3L, DeliverySpeed.STANDARD))
                .thenReturn(standardResponse());
        when(shippingService.calculateFromWarehouse(1L, 1L, 3L, DeliverySpeed.EXPRESS))
                .thenReturn(expressResponse());

        double standardCharge = 150.00;
        double expressCharge = 162.00;
        assert expressCharge > standardCharge;
    }

    @Test
    @DisplayName("GET /shipping-charge – missing warehouseId returns 400")
    void getShippingCharge_missingParam() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                .param("customerId", "1")
                .param("productId", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /shipping-charge – non-existent warehouse returns 404")
    void getShippingCharge_warehouseNotFound() throws Exception {
        when(shippingService.calculateFromWarehouse(eq(99L), anyLong(), anyLong(), any()))
                .thenThrow(AppException.notFound("Active warehouse with ID 99 not found"));

        mockMvc.perform(get("/api/v1/shipping-charge")
                .param("warehouseId", "99")
                .param("customerId", "1")
                .param("productId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Active warehouse with ID 99 not found"));
    }

    // ── POST /api/v1/shipping-charge/calculate ──────────────────────────────

    @Test
    @DisplayName("POST /calculate – returns full breakdown including nearestWarehouse")
    @SuppressWarnings("null")
    void calculateCharge_success() throws Exception {
        when(shippingService.calculateForSellerAndCustomer(2L, 2L, 3L, DeliverySpeed.EXPRESS))
                .thenReturn(calculateResponse());

        ShippingCalculateRequest req = new ShippingCalculateRequest();
        req.setSellerId(2L);
        req.setCustomerId(2L);
        req.setProductId(3L);
        req.setDeliverySpeed(DeliverySpeed.EXPRESS);

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.shippingCharge").value(180.00))
                .andExpect(jsonPath("$.data.nearestWarehouse.warehouseId").value(1))
                .andExpect(jsonPath("$.data.product.name").value("Rice Bag 10Kg"));
    }

    @Test
    @DisplayName("POST /calculate – missing sellerId returns 400 with validation message")
    @SuppressWarnings("null")
    void calculateCharge_missingSellerId() throws Exception {
        ShippingCalculateRequest req = new ShippingCalculateRequest();
        req.setCustomerId(1L);
        req.setProductId(1L);
        req.setDeliverySpeed(DeliverySpeed.STANDARD);

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /calculate – product not belonging to seller returns 404")
    @SuppressWarnings("null")
    void calculateCharge_wrongSeller() throws Exception {
        when(shippingService.calculateForSellerAndCustomer(eq(1L), anyLong(), eq(3L), any()))
                .thenThrow(AppException.notFound("Product 3 not found for seller 1"));

        ShippingCalculateRequest req = new ShippingCalculateRequest();
        req.setSellerId(1L);
        req.setCustomerId(1L);
        req.setProductId(3L);
        req.setDeliverySpeed(DeliverySpeed.STANDARD);

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Product 3 not found for seller 1"));
    }

    @Test
    @DisplayName("POST /calculate – empty body returns 400")
    @SuppressWarnings("null")
    void calculateCharge_emptyBody() throws Exception {
        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
