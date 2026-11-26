package com.stark.vms.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class StrongPasswordValidatorTest {

    private final StrongPasswordValidator validator = new StrongPasswordValidator();

    @ParameterizedTest
    @ValueSource(strings = {
            "SecurePass123!",
            "VmsAdmin@2026",
            "My$trongP4ssword",
            "A1b2c3d4!"
    })
    @DisplayName("Valid strong passwords pass validation")
    void testValidPasswords(String password) {
        assertTrue(validator.isValid(password, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Ab1!",               // Too short (< 8)
            "securepass123!",     // Missing uppercase
            "SECUREPASS123!",     // Missing lowercase
            "SecurePassword!",    // Missing digit
            "SecurePass123",      // Missing special char
            "Secure Pass123!"     // Contains whitespace
    })
    @DisplayName("Weak passwords fail validation")
    void testWeakPasswords(String password) {
        assertFalse(validator.isValid(password, null));
    }

    @Test
    @DisplayName("Null and blank values are deferred to @NotBlank")
    void testNullAndBlankHandledByNotBlank() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("   ", null));
    }
}
