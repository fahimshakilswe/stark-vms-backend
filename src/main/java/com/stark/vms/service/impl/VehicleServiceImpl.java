package com.stark.vms.service.impl;

import com.stark.vms.dto.request.VehicleRequest;
import com.stark.vms.dto.response.VehicleResponse;
import com.stark.vms.entity.Vehicle;
import com.stark.vms.exception.DuplicateResourceException;
import com.stark.vms.exception.ResourceNotFoundException;
import com.stark.vms.repository.VehicleRepository;
import com.stark.vms.service.VehicleService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional
    public VehicleResponse createVehicle(VehicleRequest request) {
        String cleanVehicleNumber = request.getVehicleNumber().trim();

        // Service-level uniqueness check
        if (vehicleRepository.existsByVehicleNumber(cleanVehicleNumber)) {
            throw new DuplicateResourceException("Vehicle with number '" + cleanVehicleNumber + "' already exists");
        }

        Vehicle vehicle = Vehicle.builder()
                .vehicleNumber(cleanVehicleNumber)
                .company(request.getCompany().trim())
                .type(request.getType().trim())
                .brand(request.getBrand().trim())
                .model(request.getModel().trim())
                .status(request.getStatus().trim())
                .build();

        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        return VehicleResponse.fromEntity(vehicle);
    }

    @Override
    @Transactional
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        Vehicle existing = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        String cleanVehicleNumber = request.getVehicleNumber().trim();

        // Check duplicate vehicle number excluding the current vehicle ID
        if (vehicleRepository.existsByVehicleNumberAndIdNot(cleanVehicleNumber, id)) {
            throw new DuplicateResourceException("Vehicle with number '" + cleanVehicleNumber + "' already exists");
        }

        existing.setVehicleNumber(cleanVehicleNumber);
        existing.setCompany(request.getCompany().trim());
        existing.setType(request.getType().trim());
        existing.setBrand(request.getBrand().trim());
        existing.setModel(request.getModel().trim());
        existing.setStatus(request.getStatus().trim());

        Vehicle updated = vehicleRepository.save(existing);
        return VehicleResponse.fromEntity(updated);
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + id);
        }
        vehicleRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponse> getVehicles(String search, String company, String type, String brand, String model, String status, Pageable pageable) {
        Specification<Vehicle> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String searchPattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("vehicleNumber")), searchPattern));
            }
            if (company != null && !company.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("company")), company.trim().toLowerCase()));
            }
            if (type != null && !type.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("type")), type.trim().toLowerCase()));
            }
            if (brand != null && !brand.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("brand")), brand.trim().toLowerCase()));
            }
            if (model != null && !model.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("model")), model.trim().toLowerCase()));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("status")), status.trim().toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return vehicleRepository.findAll(spec, pageable).map(VehicleResponse::fromEntity);
    }
}
