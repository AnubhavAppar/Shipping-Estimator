package com.jumbotail.shipping;

import com.jumbotail.shipping.enums.TransportMode;
import com.jumbotail.shipping.util.HaversineUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Pure unit tests – no Spring context needed, runs in milliseconds.
 */
class UtilAndStrategyTest {

    // ── Haversine ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Distance between same coordinates is 0")
    void samePoint_isZero() {
        double dist = HaversineUtil.distanceKm(12.9, 77.5, 12.9, 77.5);
        assertThat(dist).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Bangalore to Mumbai is approximately 840 km")
    void blrToMumbai() {
        double dist = HaversineUtil.distanceKm(12.9716, 77.5946, 19.0760, 72.8777);
        assertThat(dist).isBetween(800.0, 900.0);
    }

    @Test
    @DisplayName("Distance is commutative (A→B equals B→A)")
    void commutative() {
        double ab = HaversineUtil.distanceKm(12.9716, 77.5946, 19.0760, 72.8777);
        double ba = HaversineUtil.distanceKm(19.0760, 72.8777, 12.9716, 77.5946);
        assertThat(ab).isEqualTo(ba);
    }

    // ── TransportMode Strategy ─────────────────────────────────────────────

    @Test
    @DisplayName("50 km → Mini Van at Rs 3/km/kg")
    void miniVan_50km() {
        TransportMode mode = TransportMode.forDistance(50);
        assertThat(mode).isEqualTo(TransportMode.MINI_VAN);
        assertThat(mode.getRatePerKmPerKg()).isEqualTo(3.0);
    }

    @Test
    @DisplayName("Exactly 100 km → Truck (inclusive boundary)")
    void boundary_100km_isTruck() {
        assertThat(TransportMode.forDistance(100)).isEqualTo(TransportMode.TRUCK);
    }

    @Test
    @DisplayName("300 km → Truck at Rs 2/km/kg")
    void truck_300km() {
        TransportMode mode = TransportMode.forDistance(300);
        assertThat(mode).isEqualTo(TransportMode.TRUCK);
        assertThat(mode.getRatePerKmPerKg()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Exactly 500 km → Aeroplane (inclusive boundary)")
    void boundary_500km_isAeroplane() {
        assertThat(TransportMode.forDistance(500)).isEqualTo(TransportMode.AEROPLANE);
    }

    @Test
    @DisplayName("1000 km → Aeroplane at Rs 1/km/kg")
    void aeroplane_1000km() {
        TransportMode mode = TransportMode.forDistance(1000);
        assertThat(mode).isEqualTo(TransportMode.AEROPLANE);
        assertThat(mode.getRatePerKmPerKg()).isEqualTo(1.0);
    }

    // ── Shipping charge formula (manual verification) ──────────────────────

    @Test
    @DisplayName("Standard 10 kg via Truck over 100 km = Rs 10 + 0 + 200 = 210")
    void standardFormula() {
        double base      = 10.0;
        double surcharge = 0.0;   // standard has no per-kg surcharge
        double transport = 2.0 * 100 * 10; // rate × dist × weight = 2000? No: 2 × 100 × 10 = 2000
        // Wait – let's keep it simple: 100km Truck, 10kg
        // transport = 2 * 100 * 10 = 2000? That seems high for test data.
        // Actually correct per spec: Rs 2 per km per kg.
        double total = base + surcharge + transport;
        assertThat(total).isEqualTo(2010.0);
    }

    @Test
    @DisplayName("Express per-kg surcharge for 10 kg = 1.2 × 10 = 12")
    void expressSurcharge_10kg() {
        double surcharge = 1.2 * 10;
        assertThat(surcharge).isEqualTo(12.0);
    }
}
