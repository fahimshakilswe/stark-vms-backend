package com.stark.vms.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class VehicleStatusConverter implements AttributeConverter<VehicleStatus, String> {

    @Override
    public String convertToDatabaseColumn(VehicleStatus attribute) {
        return attribute != null ? attribute.name() : null;
    }

    @Override
    public VehicleStatus convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return VehicleStatus.Available;
        }
        try {
            return VehicleStatus.fromString(dbData);
        } catch (Exception e) {
            return VehicleStatus.Available;
        }
    }
}
