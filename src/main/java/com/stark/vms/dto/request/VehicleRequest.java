package com.stark.vms.dto.request;

import com.stark.vms.enums.FuelType;
import com.stark.vms.enums.VehicleStatus;
import com.stark.vms.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for creating or updating a vehicle")
public class VehicleRequest {

    @Schema(description = "Unique vehicle registration number", example = "DHA-METRO-GA-11-1001", maxLength = 50)
    @NotBlank(message = "Vehicle number is required")
    @Size(max = 50, message = "Vehicle number cannot exceed 50 characters")
    private String vehicleNumber;

    @Schema(description = "Vehicle category or type", example = "CAR")
    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @Schema(description = "Manufacturer brand", example = "Toyota", maxLength = 50)
    @NotBlank(message = "Brand is required")
    @Size(max = 50, message = "Brand cannot exceed 50 characters")
    private String brand;

    @Schema(description = "Vehicle model name", example = "Corolla Altis", maxLength = 50)
    @NotBlank(message = "Model is required")
    @Size(max = 50, message = "Model cannot exceed 50 characters")
    private String model;

    @Schema(description = "Manufacturing year", example = "2022")
    @Min(value = 1900, message = "Manufacturing year must be at least 1900")
    private Integer manufacturingYear;

    @Schema(description = "Vehicle exterior color", example = "Silver", maxLength = 50)
    @Size(max = 50, message = "Color cannot exceed 50 characters")
    private String color;

    @Schema(description = "Fuel type", example = "OCTANE")
    @NotNull(message = "Fuel type is required")
    private FuelType fuelType;

    @Schema(description = "Seating capacity", example = "5")
    @Positive(message = "Seating capacity must be greater than 0")
    private Integer seatingCapacity;

    @Schema(description = "Assigned driver name", example = "Rahim Uddin", maxLength = 100)
    @Size(max = 100, message = "Driver name cannot exceed 100 characters")
    private String driverName;

    @Schema(description = "Assigned driver phone number", example = "+8801711000001", maxLength = 30)
    @Size(max = 30, message = "Driver phone cannot exceed 30 characters")
    private String driverPhone;

    @Schema(description = "Operational status of the vehicle", example = "Available")
    private VehicleStatus status;
}
