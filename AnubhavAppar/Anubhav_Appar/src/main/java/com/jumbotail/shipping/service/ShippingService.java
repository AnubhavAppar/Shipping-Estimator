package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.entity.Customer;
import com.jumbotail.shipping.entity.Product;
import com.jumbotail.shipping.entity.Warehouse;
import com.jumbotail.shipping.enums.DeliverySpeed;
import com.jumbotail.shipping.enums.TransportMode;
import com.jumbotail.shipping.exception.AppException;
import com.jumbotail.shipping.repository.CustomerRepository;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import com.jumbotail.shipping.config.CacheConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * ShippingService – orchestrates all shipping charge calculations.
 *
 * Shipping charge formula:
 * total = baseCharge + (perKgSurcharge × weightKg) + (ratePerKmPerKg ×
 * distanceKm × weightKg)
 *
 * where baseCharge and perKgSurcharge come from the DeliverySpeed enum,
 * and ratePerKmPerKg comes from the TransportMode enum.
 */
@Service
@RequiredArgsConstructor
public class ShippingService {

    private final WarehouseRepository warehouseRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final DistanceService distanceService;
    private final WarehouseService warehouseService;

    /**
     * Calculates shipping from a specific warehouse to a customer for a product.
     *
     * @param warehouseId   ID of the source warehouse
     * @param customerId    ID of the destination Kirana store
     * @param productId     ID of the product being shipped (for weight)
     * @param deliverySpeed STANDARD or EXPRESS
     */
    @Cacheable(value = CacheConfig.SHIPPING_CHARGE, key = "#warehouseId + '-' + #customerId + '-' + #productId + '-' + #deliverySpeed")
    @SuppressWarnings("null")
    public ShippingChargeResponse calculateFromWarehouse(
            Long warehouseId, Long customerId, Long productId, DeliverySpeed deliverySpeed) {

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .filter(Warehouse::getIsActive)
                .orElseThrow(() -> AppException.notFound("Active warehouse with ID " + warehouseId + " not found"));

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> AppException.notFound("Customer with ID " + customerId + " not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> AppException.notFound("Product with ID " + productId + " not found"));

        return computeCharge(warehouse, customer, product, deliverySpeed, null, null);
    }

    /**
     * Full end-to-end calculation: seller → nearest warehouse → customer.
     *
     * @param sellerId      seller dropping off the product
     * @param customerId    Kirana store receiving the delivery
     * @param productId     must belong to the seller
     * @param deliverySpeed STANDARD or EXPRESS
     */
    @SuppressWarnings("null")
    public ShippingChargeResponse calculateForSellerAndCustomer(
            Long sellerId, Long customerId, Long productId, DeliverySpeed deliverySpeed) {

        // Product must belong to the seller (prevents cross-seller lookups)
        Product product = productRepository.findByIdAndSellerId(productId, sellerId)
                .orElseThrow(() -> AppException.notFound(
                        "Product " + productId + " not found for seller " + sellerId));

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> AppException.notFound("Customer with ID " + customerId + " not found"));

        // Reuse cached nearest-warehouse lookup
        NearestWarehouseResponse nearestWh = warehouseService.getNearestWarehouse(sellerId);

        Warehouse warehouse = warehouseRepository.findById(nearestWh.getWarehouseId())
                .orElseThrow(() -> AppException.notFound("Warehouse not found"));

        return computeCharge(warehouse, customer, product, deliverySpeed, nearestWh, product);
    }

    // ── Private helpers ────────────────────────────────────────────────────

    private ShippingChargeResponse computeCharge(
            Warehouse warehouse, Customer customer,
            Product product, DeliverySpeed speed,
            NearestWarehouseResponse warehouseContext,
            Product productContext) {

        double distanceKm = distanceService.getDistanceKm(
                warehouse.getLat(), warehouse.getLng(),
                customer.getLat(), customer.getLng());
        TransportMode mode = distanceService.getTransportMode(distanceKm);
        double weightKg = product.getWeightKg();

        double transportCharge = round2(mode.getRatePerKmPerKg() * distanceKm * weightKg);
        double expressKgSurcharge = round2(speed.getPerKgSurcharge() * weightKg);
        double totalCharge = round2(speed.getBaseCharge() + expressKgSurcharge + transportCharge);

        ShippingChargeResponse.Breakdown breakdown = ShippingChargeResponse.Breakdown.builder()
                .baseCharge(speed.getBaseCharge())
                .expressKgSurcharge(expressKgSurcharge)
                .transportCharge(transportCharge)
                .distanceKm(distanceKm)
                .transportMode(mode.getDisplayName())
                .deliverySpeed(speed.getDisplayName())
                .weightKg(weightKg)
                .build();

        ShippingChargeResponse.ShippingChargeResponseBuilder builder = ShippingChargeResponse.builder()
                .shippingCharge(totalCharge)
                .breakdown(breakdown);

        if (warehouseContext != null) {
            builder.nearestWarehouse(warehouseContext);
        }
        if (productContext != null) {
            builder.product(ShippingChargeResponse.ProductSummary.builder()
                    .id(productContext.getId())
                    .name(productContext.getName())
                    .weightKg(productContext.getWeightKg())
                    .build());
        }

        return builder.build();
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
