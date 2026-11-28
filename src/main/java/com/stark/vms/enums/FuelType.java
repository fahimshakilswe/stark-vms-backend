package com.stark.vms.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum FuelType {
    OCTANE,
    PETROL,
    DIESEL,
    CNG,
    LPG,
    HYBRID,
    ELECTRIC;

    @JsonCreator
    public static FuelType fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String clean = value.trim().toUpperCase();
        for (FuelType f : values()) {
            if (f.name().equalsIgnoreCase(clean)) {
                return f;
            }
        }
        throw new IllegalArgumentException("Unknown FuelType: " + value);
    }
}
