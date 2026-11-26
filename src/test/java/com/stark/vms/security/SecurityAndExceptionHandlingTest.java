package com.stark.vms.security;

import com.stark.vms.entity.Role;
import com.stark.vms.entity.User;
import com.stark.vms.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class SecurityAndExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Value("${application.security.jwt.secret-key}")
    private String jwtSecret;

    private User regularUser;
    private String regularUserToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        regularUser = userRepository.save(User.builder()
                .fullName("Standard Operator")
                .email("operator@example.com")
                .password(passwordEncoder.encode("Operator123!"))
                .role(Role.USER)
                .build());

        regularUserToken = jwtService.generateToken(regularUser);
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Public health check endpoint is accessible without authentication")
    void testPublicHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"));
    }

    @Test
    @DisplayName("Protected endpoint returns 401 JSON ErrorResponse when no token is provided")
    void testProtectedEndpointWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/v1/vehicles"));
    }

    @Test
    @DisplayName("Protected endpoint returns 401 JSON ErrorResponse for malformed JWT")
    void testProtectedEndpointWithInvalidJwtReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles")
                        .header("Authorization", "Bearer malformed.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid or expired JWT token"))
                .andExpect(jsonPath("$.path").value("/api/v1/vehicles"));
    }

    @Test
    @DisplayName("Protected endpoint returns 401 JSON ErrorResponse for expired JWT")
    void testProtectedEndpointWithExpiredJwtReturns401() throws Exception {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        String expiredToken = Jwts.builder()
                .subject(regularUser.getEmail())
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(key)
                .compact();

        mockMvc.perform(get("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("JWT token has expired"))
                .andExpect(jsonPath("$.path").value("/api/v1/vehicles"));
    }

    @Test
    @DisplayName("Login still succeeds even if a stale invalid Authorization header is sent")
    void testPublicLoginSucceedsWithStaleToken() throws Exception {
        String loginBody = """
                {
                    "email": "operator@example.com",
                    "password": "Operator123!"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .header("Authorization", "Bearer invalid.stale.token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.user.password").doesNotExist());
    }

    @Test
    @DisplayName("Valid JWT allows USER role to access protected vehicles endpoint")
    void testProtectedEndpointWithValidJwtReturns200() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pageNumber").value(0))
                .andExpect(jsonPath("$.data.pageSize").value(10));
    }

    @Test
    @DisplayName("USER role receives 403 Forbidden JSON ErrorResponse on ADMIN-only routes")
    void testUserRoleForbiddenOnAdminRouteReturns403() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access denied: you do not have permission to access this resource"))
                .andExpect(jsonPath("$.path").value("/api/v1/admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "guest@example.com", roles = "GUEST")
    @DisplayName("Insufficient role receives 403 Forbidden on vehicle endpoints")
    void testInsufficientRoleForbiddenOnVehiclesReturns403() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.path").value("/api/v1/vehicles"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    @DisplayName("ADMIN role is authorized to access vehicle endpoints")
    void testAdminRoleAllowedOnVehicles() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Registration enforces password strength and never allows role escalation")
    void testRegistrationValidationAndSafeRoleAssignment() throws Exception {
        String weakPayload = """
                {
                    "fullName": "New Driver",
                    "email": "new.driver@example.com",
                    "password": "weak",
                    "role": "ADMIN"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weakPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.password").isNotEmpty());

        String validPayloadWithSpoofedRole = """
                {
                    "fullName": "New Driver",
                    "email": "new.driver@example.com",
                    "password": "StrongPass123!",
                    "role": "ADMIN"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayloadWithSpoofedRole))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.user.role").value("USER"))
                .andExpect(jsonPath("$.data.user.password").doesNotExist())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertFalse(body.contains("StrongPass123!"));
    }

    @Test
    @DisplayName("GlobalExceptionHandler handles malformed JSON, invalid path type, invalid sort field, 404, and 405")
    void testCentralizedExceptionHandlers() throws Exception {
        // Malformed JSON
        mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + regularUserToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed or unreadable JSON request body"));

        // Invalid path variable type
        mockMvc.perform(get("/api/v1/vehicles/not-a-number")
                        .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"));

        // Invalid sortBy field
        mockMvc.perform(get("/api/v1/vehicles?sortBy=nonExistentField")
                        .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("Invalid sortBy field")));

        // Unsupported HTTP method
        mockMvc.perform(patch("/api/v1/health"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));

        // Resource not found
        mockMvc.perform(get("/api/v1/vehicles/999999")
                        .header("Authorization", "Bearer " + regularUserToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}
