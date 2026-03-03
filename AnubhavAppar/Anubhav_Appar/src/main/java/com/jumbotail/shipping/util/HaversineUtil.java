package com.jumbotail.shipping.util;

/**
 * HaversineUtil – computes the great-circle distance between two geographic
 * coordinates using the Haversine formula.
 *
 * This is a pure utility class (stateless, no Spring beans) so it is
 * straightforwardly unit-testable without any Spring context.
 */
public final class HaversineUtil {

    private static final double EARTH_RADIUS_KM = 6371.0;

    // Prevent instantiation
    private HaversineUtil() {}

    /**
     * Calculates the straight-line (as-the-crow-flies) distance in kilometres.
     *
     * @param lat1 Latitude of point A (decimal degrees)
     * @param lng1 Longitude of point A (decimal degrees)
     * @param lat2 Latitude of point B (decimal degrees)
     * @param lng2 Longitude of point B (decimal degrees)
     * @return distance in kilometres, rounded to 1 decimal place
     */
    public static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1))
                 * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double raw = EARTH_RADIUS_KM * c;

        // Round to 1 decimal for readability in responses
        return Math.round(raw * 10.0) / 10.0;
    }
}
