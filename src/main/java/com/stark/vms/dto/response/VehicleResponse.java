package com.stark.vms.dto.response;

import com.stark.vms.entity.Vehicle;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Vehicle resource representation")
public class VehicleResponse {

    @Schema(description = "Unique vehicle identifier", example = "1")
    private Long id;

    @Schema(description = "Unique vehicle registration number", example = "DHAKA-METRO-GA-1234")
    private String vehicleNumber;

    @Schema(description = "Company owning or operating the vehicle", example = "Acme Logistics")
    private String company;

    @Schema(description = "Vehicle category or type", example = "Sedan")
    private String type;

    @Schema(description = "Manufacturer brand", example = "Toyota")
    private String brand;

    @Schema(description = "Vehicle model name", example = "Corolla")
    private String model;

    @Schema(description = "Current operational status", example = "ACTIVE")
    private String status;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    public static VehicleResponse fromEntity(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .company(vehicle.getCompany())
                .type(vehicle.getType())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .status(vehicle.getStatus())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}
