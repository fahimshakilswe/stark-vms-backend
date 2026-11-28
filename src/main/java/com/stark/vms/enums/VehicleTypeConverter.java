package com.stark.vms.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class VehicleTypeConverter implements AttributeConverter<VehicleType, String> {

    @Override
    public String convertToDatabaseColumn(VehicleType attribute) {
        return attribute != null ? attribute.name() : null;
    }

    @Override
    public VehicleType convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return VehicleType.CAR;
        }
        try {
            return VehicleType.fromString(dbData);
        } catch (Exception e) {
            return VehicleType.CAR;
        }
    }
}
