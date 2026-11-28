package com.stark.vms.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum VehicleStatus {
    Available,
    Active,
    Inactive,
    Maintence;

    // Static compatibility aliases so mock data code snippets and legacy constants resolve directly
    public static final VehicleStatus AVAILABLE = Available;
    public static final VehicleStatus IN_USE = Active;
    public static final VehicleStatus MAINTENANCE = Maintence;
    public static final VehicleStatus INACTIVE = Inactive;

    @JsonCreator
    public static VehicleStatus fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String clean = value.trim();
        for (VehicleStatus s : values()) {
            if (s.name().equalsIgnoreCase(clean)) {
                return s;
            }
        }
        if ("IN_USE".equalsIgnoreCase(clean) || "INUSE".equalsIgnoreCase(clean)) {
            return Active;
        }
        if ("MAINTENANCE".equalsIgnoreCase(clean)) {
            return Maintence;
        }
        throw new IllegalArgumentException("Unknown VehicleStatus: " + value);
    }

    @JsonValue
    public String toValue() {
        return this.name();
    }
}
