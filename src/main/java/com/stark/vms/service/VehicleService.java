package com.stark.vms.service;

import com.stark.vms.dto.request.VehicleRequest;
import com.stark.vms.dto.response.VehicleResponse;
import com.stark.vms.enums.FuelType;
import com.stark.vms.enums.VehicleStatus;
import com.stark.vms.enums.VehicleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VehicleService {

    VehicleResponse createVehicle(VehicleRequest request);

    VehicleResponse getVehicleById(Long id);

    VehicleResponse updateVehicle(Long id, VehicleRequest request);

    void deleteVehicle(Long id);

    Page<VehicleResponse> getVehicles(
            String search,
            VehicleType vehicleType,
            String brand,
            String model,
            FuelType fuelType,
            VehicleStatus status,
            Pageable pageable
    );
}
