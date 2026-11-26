package com.stark.vms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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

    @Schema(description = "Unique vehicle registration number", example = "DHAKA-METRO-GA-1234", maxLength = 50)
    @NotBlank(message = "Vehicle number is required")
    @Size(max = 50, message = "Vehicle number cannot exceed 50 characters")
    private String vehicleNumber;

    @Schema(description = "Company owning or operating the vehicle", example = "Acme Logistics", maxLength = 100)
    @NotBlank(message = "Company is required")
    @Size(max = 100, message = "Company cannot exceed 100 characters")
    private String company;

    @Schema(description = "Vehicle category or type", example = "Sedan", maxLength = 50)
    @NotBlank(message = "Type is required")
    @Size(max = 50, message = "Type cannot exceed 50 characters")
    private String type;

    @Schema(description = "Manufacturer brand", example = "Toyota", maxLength = 50)
    @NotBlank(message = "Brand is required")
    @Size(max = 50, message = "Brand cannot exceed 50 characters")
    private String brand;

    @Schema(description = "Vehicle model name", example = "Corolla", maxLength = 50)
    @NotBlank(message = "Model is required")
    @Size(max = 50, message = "Model cannot exceed 50 characters")
    private String model;

    @Schema(description = "Operational status of the vehicle", example = "ACTIVE", maxLength = 30)
    @NotBlank(message = "Status is required")
    @Size(max = 30, message = "Status cannot exceed 30 characters")
    private String status;
}
