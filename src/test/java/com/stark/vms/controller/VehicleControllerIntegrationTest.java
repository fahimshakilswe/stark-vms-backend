package com.stark.vms.controller;

import com.stark.vms.entity.Role;
import com.stark.vms.entity.User;
import com.stark.vms.entity.Vehicle;
import com.stark.vms.enums.FuelType;
import com.stark.vms.enums.VehicleStatus;
import com.stark.vms.enums.VehicleType;
import com.stark.vms.repository.UserRepository;
import com.stark.vms.repository.VehicleRepository;
import com.stark.vms.security.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class VehicleControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String authToken;

    @BeforeEach
    void setUp() {
        vehicleRepository.deleteAll();
        userRepository.deleteAll();

        User user = userRepository.save(User.builder()
                .fullName("Fleet Manager")
                .email("fleet@example.com")
                .password(passwordEncoder.encode("FleetPass123!"))
                .role(Role.USER)
                .build());

        authToken = jwtService.generateToken(user);
    }

    @AfterEach
    void tearDown() {
        vehicleRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Unauthenticated vehicle requests are rejected with 401")
    void testUnauthorizedVehicleAccess() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Create vehicle persists record in database and returns 201 Created")
    void testCreateVehiclePersistsRecord() throws Exception {
        String payload = """
                {
                    "vehicleNumber": "DHA-METRO-GA-11-1001",
                    "vehicleType": "CAR",
                    "brand": "Toyota",
                    "model": "Corolla Altis",
                    "manufacturingYear": 2022,
                    "color": "Silver",
                    "fuelType": "OCTANE",
                    "seatingCapacity": 5,
                    "driverName": "Rahim Uddin",
                    "driverPhone": "+8801711000001",
                    "status": "Available"
                }
                """;

        mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Vehicle created successfully"))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.vehicleNumber").value("DHA-METRO-GA-11-1001"))
                .andExpect(jsonPath("$.data.vehicleType").value("CAR"))
                .andExpect(jsonPath("$.data.brand").value("Toyota"))
                .andExpect(jsonPath("$.data.model").value("Corolla Altis"))
                .andExpect(jsonPath("$.data.manufacturingYear").value(2022))
                .andExpect(jsonPath("$.data.color").value("Silver"))
                .andExpect(jsonPath("$.data.fuelType").value("OCTANE"))
                .andExpect(jsonPath("$.data.seatingCapacity").value(5))
                .andExpect(jsonPath("$.data.driverName").value("Rahim Uddin"))
                .andExpect(jsonPath("$.data.driverPhone").value("+8801711000001"))
                .andExpect(jsonPath("$.data.status").value("Available"))
                .andExpect(jsonPath("$.data.createdAt").exists())
                .andExpect(jsonPath("$.data.updatedAt").exists());

        assertTrue(vehicleRepository.existsByVehicleNumber("DHA-METRO-GA-11-1001"));
    }

    @Test
    @DisplayName("Create vehicle rejects duplicate vehicleNumber with 409 Conflict")
    void testDuplicateVehicleNumberRejected() throws Exception {
        vehicleRepository.save(Vehicle.builder()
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
                .build());

        String duplicatePayload = """
                {
                    "vehicleNumber": "DHA-METRO-GA-11-1001",
                    "vehicleType": "SUV",
                    "brand": "Honda",
                    "model": "CR-V",
                    "fuelType": "PETROL",
                    "status": "Available"
                }
                """;

        mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatePayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("DHA-METRO-GA-11-1001")));
    }

    @Test
    @DisplayName("Create vehicle returns 400 validationErrors for missing required fields")
    void testVehicleValidationErrorsReturn400() throws Exception {
        String emptyPayload = """
                {
                    "vehicleNumber": "",
                    "brand": "",
                    "model": ""
                }
                """;

        mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.vehicleNumber").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.brand").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.model").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.vehicleType").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.fuelType").isNotEmpty());
    }

    @Test
    @DisplayName("Get vehicles supports default pagination (page=0, size=10) and subsequent pages")
    void testPaginationDefaultsAndMetadata() throws Exception {
        List<Vehicle> batch = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            batch.add(Vehicle.builder()
                    .vehicleNumber(String.format("DHA-METRO-GA-11-%04d", i))
                    .vehicleType(VehicleType.CAR)
                    .brand("Toyota")
                    .model("Corolla")
                    .fuelType(FuelType.OCTANE)
                    .status(VehicleStatus.Available)
                    .build());
        }
        vehicleRepository.saveAll(batch);

        // Page 0 (default size = 10)
        mockMvc.perform(get("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content", hasSize(10)))
                .andExpect(jsonPath("$.data.pageNumber").value(0))
                .andExpect(jsonPath("$.data.pageSize").value(10))
                .andExpect(jsonPath("$.data.totalElements").value(12))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.last").value(false))
                .andExpect(jsonPath("$.data.hasNext").value(true));

        // Page 1 (remaining 2 items) with ascending sort
        mockMvc.perform(get("/api/v1/vehicles?page=1&size=10&sortBy=vehicleNumber&sortDir=asc")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.pageNumber").value(1))
                .andExpect(jsonPath("$.data.last").value(true))
                .andExpect(jsonPath("$.data.hasNext").value(false))
                .andExpect(jsonPath("$.data.content[0].vehicleNumber").value("DHA-METRO-GA-11-0011"));
    }

    @Test
    @DisplayName("Get vehicles supports search by vehicleNumber and multi-field filtering")
    void testSearchAndFiltering() throws Exception {
        vehicleRepository.saveAll(List.of(
                Vehicle.builder()
                        .vehicleNumber("DHA-METRO-GA-1001")
                        .vehicleType(VehicleType.TRUCK)
                        .brand("Volvo")
                        .model("FH16")
                        .fuelType(FuelType.DIESEL)
                        .driverName("Rahim")
                        .status(VehicleStatus.Active)
                        .build(),
                Vehicle.builder()
                        .vehicleNumber("DHA-METRO-KHA-2002")
                        .vehicleType(VehicleType.VAN)
                        .brand("Ford")
                        .model("Transit")
                        .fuelType(FuelType.PETROL)
                        .driverName("Karim")
                        .status(VehicleStatus.Maintence)
                        .build(),
                Vehicle.builder()
                        .vehicleNumber("CTG-METRO-GA-3003")
                        .vehicleType(VehicleType.TRUCK)
                        .brand("Scania")
                        .model("R500")
                        .fuelType(FuelType.DIESEL)
                        .driverName("Habib")
                        .status(VehicleStatus.Active)
                        .build()
        ));

        // Search by vehicleNumber
        mockMvc.perform(get("/api/v1/vehicles?search=KHA-2002")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].vehicleNumber").value("DHA-METRO-KHA-2002"));

        // Filter by vehicleType, brand, model, fuelType, status
        mockMvc.perform(get("/api/v1/vehicles")
                        .param("vehicleType", "TRUCK")
                        .param("brand", "Volvo")
                        .param("model", "FH16")
                        .param("fuelType", "DIESEL")
                        .param("status", "Active")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].vehicleNumber").value("DHA-METRO-GA-1001"));
    }

    @Test
    @DisplayName("Get by ID, Update (same number allowed, conflicting number rejected), and Delete flow")
    void testGetUpdateAndDeleteVehicleFlow() throws Exception {
        Vehicle first = vehicleRepository.save(Vehicle.builder()
                .vehicleNumber("DHA-METRO-GA-1111")
                .vehicleType(VehicleType.CAR)
                .brand("Toyota")
                .model("Camry")
                .fuelType(FuelType.OCTANE)
                .status(VehicleStatus.Available)
                .build());

        Vehicle second = vehicleRepository.save(Vehicle.builder()
                .vehicleNumber("DHA-METRO-GA-2222")
                .vehicleType(VehicleType.SUV)
                .brand("Honda")
                .model("CR-V")
                .fuelType(FuelType.PETROL)
                .status(VehicleStatus.Available)
                .build());

        // Get by ID
        mockMvc.perform(get("/api/v1/vehicles/{id}", first.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.vehicleNumber").value("DHA-METRO-GA-1111"));

        // Update keeping own vehicleNumber -> 200 OK
        String validUpdatePayload = """
                {
                    "vehicleNumber": "DHA-METRO-GA-1111",
                    "vehicleType": "CAR",
                    "brand": "Toyota",
                    "model": "Camry Hybrid",
                    "fuelType": "OCTANE",
                    "status": "Maintence"
                }
                """;

        mockMvc.perform(put("/api/v1/vehicles/{id}", first.getId())
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.model").value("Camry Hybrid"))
                .andExpect(jsonPath("$.data.status").value("Maintence"));

        // Update to another existing vehicle's number -> 409 Conflict
        String conflictingUpdatePayload = """
                {
                    "vehicleNumber": "DHA-METRO-GA-2222",
                    "vehicleType": "CAR",
                    "brand": "Toyota",
                    "model": "Camry Hybrid",
                    "fuelType": "OCTANE",
                    "status": "Available"
                }
                """;

        mockMvc.perform(put("/api/v1/vehicles/{id}", first.getId())
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conflictingUpdatePayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Delete first vehicle -> 200 OK and removed from DB
        mockMvc.perform(delete("/api/v1/vehicles/{id}", first.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Vehicle deleted successfully"));

        assertFalse(vehicleRepository.existsById(first.getId()));
        assertTrue(vehicleRepository.existsById(second.getId()));

        // Subsequent GET returns 404 Not Found
        mockMvc.perform(get("/api/v1/vehicles/{id}", first.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
