package com.stark.vms.service;

import com.stark.vms.dto.request.VehicleRequest;
import com.stark.vms.dto.response.VehicleResponse;
import com.stark.vms.entity.Vehicle;
import com.stark.vms.enums.FuelType;
import com.stark.vms.enums.VehicleStatus;
import com.stark.vms.enums.VehicleType;
import com.stark.vms.exception.DuplicateResourceException;
import com.stark.vms.exception.ResourceNotFoundException;
import com.stark.vms.repository.VehicleRepository;
import com.stark.vms.service.impl.VehicleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private VehicleRequest sampleRequest;
    private Vehicle sampleVehicle;

    @BeforeEach
    void setUp() {
        sampleRequest = VehicleRequest.builder()
                .vehicleNumber("DHA-METRO-GA-11-1001")
                .vehicleType(VehicleType.CAR)
                .brand("Toyota")
                .model("Corolla Altis")
                .manufacturingYear(2022)
                .color("Silver")
                .fuelType(FuelType.OCTANE)
                .seatingCapacity(5)
                .driverName("Rahim Uddin")
                .driverPhone("+8801711000001")
                .status(VehicleStatus.Available)
                .build();

        sampleVehicle = Vehicle.builder()
                .id(1L)
                .vehicleNumber("DHA-METRO-GA-11-1001")
                .vehicleType(VehicleType.CAR)
                .brand("Toyota")
                .model("Corolla Altis")
                .manufacturingYear(2022)
                .color("Silver")
                .fuelType(FuelType.OCTANE)
                .seatingCapacity(5)
                .driverName("Rahim Uddin")
                .driverPhone("+8801711000001")
                .status(VehicleStatus.Available)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Create vehicle succeeds when vehicle number is unique")
    void testCreateVehicleSuccess() {
        when(vehicleRepository.existsByVehicleNumber("DHA-METRO-GA-11-1001")).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(sampleVehicle);

        VehicleResponse response = vehicleService.createVehicle(sampleRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("DHA-METRO-GA-11-1001", response.getVehicleNumber());
        assertEquals(VehicleType.CAR, response.getVehicleType());
        assertEquals("Toyota", response.getBrand());
        assertEquals("Corolla Altis", response.getModel());
        assertEquals(VehicleStatus.Available, response.getStatus());

        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Create vehicle throws DuplicateResourceException on duplicate vehicle number")
    void testCreateVehicleDuplicateNumberThrowsException() {
        when(vehicleRepository.existsByVehicleNumber("DHA-METRO-GA-11-1001")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> vehicleService.createVehicle(sampleRequest));

        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Get vehicle by ID succeeds when found")
    void testGetVehicleByIdSuccess() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(sampleVehicle));

        VehicleResponse response = vehicleService.getVehicleById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("DHA-METRO-GA-11-1001", response.getVehicleNumber());
        assertEquals(VehicleType.CAR, response.getVehicleType());
    }

    @Test
    @DisplayName("Get vehicle by ID throws ResourceNotFoundException when not found")
    void testGetVehicleByIdNotFound() {
        when(vehicleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vehicleService.getVehicleById(99L));
    }

    @Test
    @DisplayName("Get vehicles returns paginated responses mapped from repository specification query")
    @SuppressWarnings("unchecked")
    void testGetVehiclesPagination() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Vehicle> page = new PageImpl<>(List.of(sampleVehicle), pageable, 1);

        when(vehicleRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        Page<VehicleResponse> result = vehicleService.getVehicles(
                "DHA-METRO", VehicleType.CAR, "Toyota", "Corolla Altis", FuelType.OCTANE, VehicleStatus.Available, pageable
        );

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("DHA-METRO-GA-11-1001", result.getContent().get(0).getVehicleNumber());
        verify(vehicleRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Update vehicle succeeds when vehicle number is unique for this ID")
    void testUpdateVehicleSuccess() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(sampleVehicle));
        when(vehicleRepository.existsByVehicleNumberAndIdNot("DHA-METRO-GA-11-1001", 1L)).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(sampleVehicle);

        VehicleResponse response = vehicleService.updateVehicle(1L, sampleRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(vehicleRepository, times(1)).save(sampleVehicle);
    }

    @Test
    @DisplayName("Update vehicle throws DuplicateResourceException when another vehicle has the same number")
    void testUpdateVehicleDuplicateNumberThrowsException() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(sampleVehicle));
        when(vehicleRepository.existsByVehicleNumberAndIdNot("DHA-METRO-GA-11-1001", 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> vehicleService.updateVehicle(1L, sampleRequest));

        verify(vehicleRepository, never()).save(sampleVehicle);
    }

    @Test
    @DisplayName("Update vehicle throws ResourceNotFoundException when vehicle does not exist")
    void testUpdateVehicleNotFound() {
        when(vehicleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vehicleService.updateVehicle(99L, sampleRequest));
    }

    @Test
    @DisplayName("Delete vehicle succeeds when vehicle exists")
    void testDeleteVehicleSuccess() {
        when(vehicleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(vehicleRepository).deleteById(1L);

        assertDoesNotThrow(() -> vehicleService.deleteVehicle(1L));
        verify(vehicleRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Delete vehicle throws ResourceNotFoundException when vehicle does not exist")
    void testDeleteVehicleNotFound() {
        when(vehicleRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> vehicleService.deleteVehicle(99L));
        verify(vehicleRepository, never()).deleteById(99L);
    }
}
