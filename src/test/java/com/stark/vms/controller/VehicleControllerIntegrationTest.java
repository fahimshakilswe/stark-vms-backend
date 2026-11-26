package com.stark.vms.controller;

import com.stark.vms.entity.Role;
import com.stark.vms.entity.User;
import com.stark.vms.entity.Vehicle;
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
                    "vehicleNumber": "DHAKA-METRO-GA-1234",
                    "company": "Acme Logistics",
                    "type": "Sedan",
                    "brand": "Toyota",
                    "model": "Corolla",
                    "status": "ACTIVE"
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
                .andExpect(jsonPath("$.data.vehicleNumber").value("DHAKA-METRO-GA-1234"))
                .andExpect(jsonPath("$.data.company").value("Acme Logistics"))
                .andExpect(jsonPath("$.data.type").value("Sedan"))
                .andExpect(jsonPath("$.data.brand").value("Toyota"))
                .andExpect(jsonPath("$.data.model").value("Corolla"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.createdAt").exists())
                .andExpect(jsonPath("$.data.updatedAt").exists());

        assertTrue(vehicleRepository.existsByVehicleNumber("DHAKA-METRO-GA-1234"));
    }

    @Test
    @DisplayName("Create vehicle rejects duplicate vehicleNumber with 409 Conflict")
    void testDuplicateVehicleNumberRejected() throws Exception {
        vehicleRepository.save(Vehicle.builder()
                .vehicleNumber("DHAKA-METRO-GA-1234")
                .company("Acme Logistics")
                .type("Sedan")
                .brand("Toyota")
                .model("Corolla")
                .status("ACTIVE")
                .build());

        String duplicatePayload = """
                {
                    "vehicleNumber": "DHAKA-METRO-GA-1234",
                    "company": "Beta Transport",
                    "type": "SUV",
                    "brand": "Honda",
                    "model": "CR-V",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatePayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("DHAKA-METRO-GA-1234")));
    }

    @Test
    @DisplayName("Create vehicle returns 400 validationErrors for missing required fields")
    void testVehicleValidationErrorsReturn400() throws Exception {
        String emptyPayload = """
                {
                    "vehicleNumber": "",
                    "company": "",
                    "type": "",
                    "brand": "",
                    "model": "",
                    "status": ""
                }
                """;

        mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.vehicleNumber").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.company").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.type").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.brand").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.model").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.status").isNotEmpty());
    }

    @Test
    @DisplayName("Get vehicles supports default pagination (page=0, size=10) and subsequent pages")
    void testPaginationDefaultsAndMetadata() throws Exception {
        List<Vehicle> batch = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            batch.add(Vehicle.builder()
                    .vehicleNumber(String.format("DHAKA-METRO-GA-%04d", i))
                    .company("Acme Logistics")
                    .type("Sedan")
                    .brand("Toyota")
                    .model("Corolla")
                    .status("ACTIVE")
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
                .andExpect(jsonPath("$.data.last").value(false));

        // Page 1 (remaining 2 items) with ascending sort
        mockMvc.perform(get("/api/v1/vehicles?page=1&size=10&sortBy=vehicleNumber&sortDir=asc")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.pageNumber").value(1))
                .andExpect(jsonPath("$.data.last").value(true))
                .andExpect(jsonPath("$.data.content[0].vehicleNumber").value("DHAKA-METRO-GA-0011"));
    }

    @Test
    @DisplayName("Get vehicles supports search by vehicleNumber and multi-field filtering")
    void testSearchAndFiltering() throws Exception {
        vehicleRepository.saveAll(List.of(
                Vehicle.builder()
                        .vehicleNumber("DHAKA-METRO-GA-1001")
                        .company("Acme Logistics")
                        .type("Truck")
                        .brand("Volvo")
                        .model("FH16")
                        .status("ACTIVE")
                        .build(),
                Vehicle.builder()
                        .vehicleNumber("DHAKA-METRO-KHA-2002")
                        .company("Beta Fleet")
                        .type("Van")
                        .brand("Ford")
                        .model("Transit")
                        .status("MAINTENANCE")
                        .build(),
                Vehicle.builder()
                        .vehicleNumber("CHITTAGONG-GA-3003")
                        .company("Acme Logistics")
                        .type("Truck")
                        .brand("Scania")
                        .model("R500")
                        .status("ACTIVE")
                        .build()
        ));

        // Search by vehicleNumber
        mockMvc.perform(get("/api/v1/vehicles?search=KHA-2002")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].vehicleNumber").value("DHAKA-METRO-KHA-2002"));

        // Filter by company, type, brand, model, status
        mockMvc.perform(get("/api/v1/vehicles")
                        .param("company", "Acme Logistics")
                        .param("type", "Truck")
                        .param("brand", "Volvo")
                        .param("model", "FH16")
                        .param("status", "ACTIVE")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].vehicleNumber").value("DHAKA-METRO-GA-1001"));
    }

    @Test
    @DisplayName("Get by ID, Update (same number allowed, conflicting number rejected), and Delete flow")
    void testGetUpdateAndDeleteVehicleFlow() throws Exception {
        Vehicle first = vehicleRepository.save(Vehicle.builder()
                .vehicleNumber("DHAKA-METRO-GA-1111")
                .company("Acme Logistics")
                .type("Sedan")
                .brand("Toyota")
                .model("Camry")
                .status("ACTIVE")
                .build());

        Vehicle second = vehicleRepository.save(Vehicle.builder()
                .vehicleNumber("DHAKA-METRO-GA-2222")
                .company("Beta Fleet")
                .type("SUV")
                .brand("Honda")
                .model("CR-V")
                .status("ACTIVE")
                .build());

        // Get by ID
        mockMvc.perform(get("/api/v1/vehicles/{id}", first.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.vehicleNumber").value("DHAKA-METRO-GA-1111"));

        // Update keeping own vehicleNumber -> 200 OK
        String validUpdatePayload = """
                {
                    "vehicleNumber": "DHAKA-METRO-GA-1111",
                    "company": "Acme Logistics",
                    "type": "Sedan",
                    "brand": "Toyota",
                    "model": "Camry Hybrid",
                    "status": "MAINTENANCE"
                }
                """;

        mockMvc.perform(put("/api/v1/vehicles/{id}", first.getId())
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.model").value("Camry Hybrid"))
                .andExpect(jsonPath("$.data.status").value("MAINTENANCE"));

        // Update to another existing vehicle's number -> 409 Conflict
        String conflictingUpdatePayload = """
                {
                    "vehicleNumber": "DHAKA-METRO-GA-2222",
                    "company": "Acme Logistics",
                    "type": "Sedan",
                    "brand": "Toyota",
                    "model": "Camry Hybrid",
                    "status": "ACTIVE"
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
