package com.stark.vms.controller;

import com.stark.vms.entity.Role;
import com.stark.vms.entity.User;
import com.stark.vms.repository.UserRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Register creates persisted user with BCrypt password, USER role, and JWT token")
    void testRegisterPersistsUserWithHashedPassword() throws Exception {
        String requestBody = """
                {
                    "fullName": "Jane Doe",
                    "email": "Jane.Doe@Example.com",
                    "password": "StrongPass123!"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.fullName").value("Jane Doe"))
                .andExpect(jsonPath("$.data.user.email").value("jane.doe@example.com"))
                .andExpect(jsonPath("$.data.user.role").value("USER"))
                .andExpect(jsonPath("$.data.user.password").doesNotExist());

        User saved = userRepository.findByEmail("jane.doe@example.com").orElseThrow();
        assertEquals(Role.USER, saved.getRole());
        assertNotEquals("StrongPass123!", saved.getPassword());
        assertTrue(passwordEncoder.matches("StrongPass123!", saved.getPassword()));
    }

    @Test
    @DisplayName("Register rejects duplicate email (case-insensitive) with 409 Conflict")
    void testRegisterDuplicateEmailReturns409() throws Exception {
        userRepository.save(User.builder()
                .fullName("Existing User")
                .email("duplicate@example.com")
                .password(passwordEncoder.encode("StrongPass123!"))
                .role(Role.USER)
                .build());

        String requestBody = """
                {
                    "fullName": "Another User",
                    "email": "Duplicate@Example.com",
                    "password": "StrongPass123!"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/v1/auth/register"));
    }

    @Test
    @DisplayName("Register rejects invalid email, blank name, and weak password with 400 validationErrors")
    void testRegisterValidationErrorsReturn400() throws Exception {
        String invalidBody = """
                {
                    "fullName": "",
                    "email": "not-an-email",
                    "password": "weak"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.fullName").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.email").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.password").isNotEmpty());
    }

    @Test
    @DisplayName("Login succeeds with registered credentials and returns JWT")
    void testLoginSuccessReturnsJwt() throws Exception {
        userRepository.save(User.builder()
                .fullName("John Doe")
                .email("john.doe@example.com")
                .password(passwordEncoder.encode("StrongPass123!"))
                .role(Role.USER)
                .build());

        String loginBody = """
                {
                    "email": "JOHN.DOE@example.com",
                    "password": "StrongPass123!"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.data.user.password").doesNotExist());
    }

    @Test
    @DisplayName("Login rejects wrong password and unknown email with 401 Unauthorized")
    void testLoginInvalidCredentialsReturns401() throws Exception {
        userRepository.save(User.builder()
                .fullName("John Doe")
                .email("john.doe@example.com")
                .password(passwordEncoder.encode("StrongPass123!"))
                .role(Role.USER)
                .build());

        String wrongPasswordBody = """
                {
                    "email": "john.doe@example.com",
                    "password": "WrongPassword1!"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wrongPasswordBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        String unknownEmailBody = """
                {
                    "email": "unknown@example.com",
                    "password": "StrongPass123!"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(unknownEmailBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }
}
