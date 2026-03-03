package com.jumbotail.shipping.enums;

/**
 * TransportMode – Strategy pattern implemented as an enum.
 *
 * Each constant IS the strategy: it knows its own distance range and rate.
 * Adding a new transport mode requires only adding a constant here.
 * No other class needs to change.
 */
public enum TransportMode {

    MINI_VAN(100, 3.0, "Mini Van"),
    TRUCK(500, 2.0, "Truck"),
    AEROPLANE(Double.MAX_VALUE, 1.0, "Aeroplane");

    private final double maxKm;
    private final double ratePerKmPerKg;
    private final String displayName;

    TransportMode(double maxKm, double ratePerKmPerKg, String displayName) {
        this.maxKm = maxKm;
        this.ratePerKmPerKg = ratePerKmPerKg;
        this.displayName = displayName;
    }

    public double getRatePerKmPerKg() {
        return ratePerKmPerKg;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Selects the correct transport mode for a given distance.
     *
     * @param distanceKm distance in kilometres
     * @return the applicable TransportMode
     */
    public static TransportMode forDistance(double distanceKm) {
        for (TransportMode mode : values()) {
            if (distanceKm < mode.maxKm) {
                return mode;
            }
        }
        return AEROPLANE;
    }
}
