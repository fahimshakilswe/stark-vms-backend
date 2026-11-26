package com.stark.vms.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator implementation for {@link StrongPassword}.
 */
public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 64;
    private static final Pattern STRONG_PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9\\s])\\S{" + MIN_LENGTH + "," + MAX_LENGTH + "}$"
    );

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Leave null/blank handling to @NotBlank to avoid duplicate field error messages
        if (value == null || value.isBlank()) {
            return true;
        }
        return STRONG_PASSWORD_PATTERN.matcher(value).matches();
    }
}
