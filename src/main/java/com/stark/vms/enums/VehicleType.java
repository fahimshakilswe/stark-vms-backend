package com.stark.vms.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum VehicleType {
    CAR,
    SUV,
    MICROBUS,
    VAN,
    TRUCK,
    PICKUP,
    BUS,
    MOTORCYCLE;

    @JsonCreator
    public static VehicleType fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String clean = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        for (VehicleType t : values()) {
            if (t.name().equalsIgnoreCase(clean)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown VehicleType: " + value);
    }
}
