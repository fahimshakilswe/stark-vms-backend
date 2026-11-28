package com.stark.vms.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FuelTypeConverter implements AttributeConverter<FuelType, String> {

    @Override
    public String convertToDatabaseColumn(FuelType attribute) {
        return attribute != null ? attribute.name() : null;
    }

    @Override
    public FuelType convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return FuelType.OCTANE;
        }
        try {
            return FuelType.fromString(dbData);
        } catch (Exception e) {
            return FuelType.OCTANE;
        }
    }
}
