package com.stark.vms.service;

import com.stark.vms.dto.request.VehicleRequest;
import com.stark.vms.dto.response.VehicleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VehicleService {

    VehicleResponse createVehicle(VehicleRequest request);

    VehicleResponse getVehicleById(Long id);

    VehicleResponse updateVehicle(Long id, VehicleRequest request);

    void deleteVehicle(Long id);

    Page<VehicleResponse> getVehicles(String search, String company, String type, String brand, String model, String status, Pageable pageable);
}
