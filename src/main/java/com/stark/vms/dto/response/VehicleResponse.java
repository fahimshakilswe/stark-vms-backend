package com.stark.vms.dto.response;

import com.stark.vms.entity.Vehicle;
import com.stark.vms.enums.FuelType;
import com.stark.vms.enums.VehicleStatus;
import com.stark.vms.enums.VehicleType;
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

    @Schema(description = "Unique vehicle registration number", example = "DHA-METRO-GA-11-1001")
    private String vehicleNumber;

    @Schema(description = "Vehicle category or type", example = "CAR")
    private VehicleType vehicleType;

    @Schema(description = "Manufacturer brand", example = "Toyota")
    private String brand;

    @Schema(description = "Vehicle model name", example = "Corolla Altis")
    private String model;

    @Schema(description = "Manufacturing year", example = "2022")
    private Integer manufacturingYear;

    @Schema(description = "Vehicle exterior color", example = "Silver")
    private String color;

    @Schema(description = "Fuel type", example = "OCTANE")
    private FuelType fuelType;

    @Schema(description = "Seating capacity", example = "5")
    private Integer seatingCapacity;

    @Schema(description = "Assigned driver name", example = "Rahim Uddin")
    private String driverName;

    @Schema(description = "Assigned driver phone number", example = "+8801711000001")
    private String driverPhone;

    @Schema(description = "Current operational status", example = "Available")
    private VehicleStatus status;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    public static VehicleResponse fromEntity(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleType(vehicle.getVehicleType())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .manufacturingYear(vehicle.getManufacturingYear())
                .color(vehicle.getColor())
                .fuelType(vehicle.getFuelType())
                .seatingCapacity(vehicle.getSeatingCapacity())
                .driverName(vehicle.getDriverName())
                .driverPhone(vehicle.getDriverPhone())
                .status(vehicle.getStatus())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }

    public static VehicleResponse from(Vehicle vehicle) {
        return fromEntity(vehicle);
    }
}
