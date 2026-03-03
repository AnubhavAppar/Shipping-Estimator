package com.jumbotail.shipping.enums;

/**
 * DeliverySpeed – encodes the two supported delivery speeds and their charges.
 *
 * baseCharge:       flat Rs charged regardless of weight/distance
 * perKgSurcharge:   extra Rs per kg (0 for standard, 1.2 for express)
 */
public enum DeliverySpeed {

    STANDARD("Standard", 10.0, 0.0),
    EXPRESS("Express", 10.0, 1.2);

    private final String displayName;
    private final double baseCharge;
    private final double perKgSurcharge;

    DeliverySpeed(String displayName, double baseCharge, double perKgSurcharge) {
        this.displayName = displayName;
        this.baseCharge = baseCharge;
        this.perKgSurcharge = perKgSurcharge;
    }

    public String getDisplayName()    { return displayName; }
    public double getBaseCharge()     { return baseCharge; }
    public double getPerKgSurcharge() { return perKgSurcharge; }
}
