package com.stark.vms.config;

import com.stark.vms.entity.Role;
import com.stark.vms.entity.User;
import com.stark.vms.entity.Vehicle;
import com.stark.vms.enums.FuelType;
import com.stark.vms.enums.VehicleStatus;
import com.stark.vms.enums.VehicleType;
import com.stark.vms.repository.UserRepository;
import com.stark.vms.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DataSeederTest {

    private VehicleRepository vehicleRepository;
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private DataSeeder dataSeeder;

    @BeforeEach
    void setUp() {
        vehicleRepository = mock(VehicleRepository.class);
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        dataSeeder = new DataSeeder();

        when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> "encoded_" + invocation.getArgument(0));
    }

    @Test
    @DisplayName("DataSeeder seeds 2 users and 20 vehicles when missing")
    void testSeedDataWhenEmpty() throws Exception {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(vehicleRepository.existsByVehicleNumber(anyString())).thenReturn(false);

        CommandLineRunner runner = dataSeeder.seedData(vehicleRepository, userRepository, passwordEncoder);
        runner.run();

        // Verify users saved individually
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(2)).save(userCaptor.capture());
        List<User> savedUsers = userCaptor.getAllValues();
        assertEquals(2, savedUsers.size());

        User fleetManager = savedUsers.stream()
                .filter(u -> "fleet@stark.com".equals(u.getEmail()))
                .findFirst()
                .orElse(null);
        assertNotNull(fleetManager);
        assertEquals(Role.USER, fleetManager.getRole());
        assertEquals("encoded_FleetPass123!", fleetManager.getPassword());

        User admin = savedUsers.stream()
                .filter(u -> "admin@stark.com".equals(u.getEmail()))
                .findFirst()
                .orElse(null);
        assertNotNull(admin);
        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals("encoded_AdminPass123!", admin.getPassword());

        // Verify vehicles seeded (20 mock vehicles)
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Vehicle>> vehicleCaptor = ArgumentCaptor.forClass(List.class);
        verify(vehicleRepository, times(1)).saveAll(vehicleCaptor.capture());
        List<Vehicle> savedVehicles = vehicleCaptor.getValue();
        assertEquals(20, savedVehicles.size());

        // Check specific vehicles from the 20 mock records
        Vehicle v1 = savedVehicles.stream().filter(v -> "DHA-METRO-GA-11-1001".equals(v.getVehicleNumber())).findFirst().orElse(null);
        assertNotNull(v1);
        assertEquals(VehicleType.CAR, v1.getVehicleType());
        assertEquals("Toyota", v1.getBrand());
        assertEquals("Corolla Altis", v1.getModel());
        assertEquals(2022, v1.getManufacturingYear());
        assertEquals("Silver", v1.getColor());
        assertEquals(FuelType.OCTANE, v1.getFuelType());
        assertEquals(5, v1.getSeatingCapacity());
        assertEquals("Rahim Uddin", v1.getDriverName());
        assertEquals("+8801711000001", v1.getDriverPhone());
        assertEquals(VehicleStatus.AVAILABLE, v1.getStatus());

        Vehicle v12 = savedVehicles.stream().filter(v -> "DHA-METRO-BA-23-7001".equals(v.getVehicleNumber())).findFirst().orElse(null);
        assertNotNull(v12);
        assertEquals(VehicleType.BUS, v12.getVehicleType());
        assertEquals("Hino", v12.getBrand());
        assertEquals(FuelType.DIESEL, v12.getFuelType());

        Vehicle v20 = savedVehicles.stream().filter(v -> "RAJ-METRO-CHA-15-9005".equals(v.getVehicleNumber())).findFirst().orElse(null);
        assertNotNull(v20);
        assertEquals(VehicleType.MICROBUS, v20.getVehicleType());
        assertEquals("Noah", v20.getModel());
        assertEquals(FuelType.HYBRID, v20.getFuelType());
        assertEquals(VehicleStatus.INACTIVE, v20.getStatus());
    }

    @Test
    @DisplayName("DataSeeder skips seeding when users and vehicles already exist")
    void testSeedDataWhenNotEmpty() throws Exception {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        when(vehicleRepository.existsByVehicleNumber(anyString())).thenReturn(true);

        CommandLineRunner runner = dataSeeder.seedData(vehicleRepository, userRepository, passwordEncoder);
        runner.run();

        verify(userRepository, never()).save(any(User.class));
        verify(vehicleRepository, never()).saveAll(anyList());
    }
}
