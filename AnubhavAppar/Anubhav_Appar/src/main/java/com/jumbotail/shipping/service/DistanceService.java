package com.jumbotail.shipping.service;

import com.jumbotail.shipping.enums.TransportMode;
import com.jumbotail.shipping.util.HaversineUtil;
import org.springframework.stereotype.Service;

/**
 * DistanceService – thin service that delegates to HaversineUtil for distance
 * computation and to TransportMode (Strategy enum) for mode selection.
 *
 * Keeping this as a @Service (rather than a static util call inside other
 * services) makes it easy to mock in unit tests and to swap the distance
 * algorithm (e.g., to Google Maps API) in future without touching callers.
 */
@Service
public class DistanceService {

    /**
     * Computes the great-circle distance in kilometres between two coordinates.
     */
    public double getDistanceKm(double lat1, double lng1, double lat2, double lng2) {
        return HaversineUtil.distanceKm(lat1, lng1, lat2, lng2);
    }

    /**
     * Returns the transport mode appropriate for the given distance.
     * Delegates to the TransportMode Strategy enum.
     */
    public TransportMode getTransportMode(double distanceKm) {
        return TransportMode.forDistance(distanceKm);
    }
}
