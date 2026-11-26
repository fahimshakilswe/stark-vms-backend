package com.stark.vms.dto.request;

import com.stark.vms.validation.StrongPassword;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for registering a new user account")
public class RegisterRequest {

    @Schema(description = "Full name of the user", example = "John Doe", minLength = 2, maxLength = 100)
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @Schema(description = "Unique email address used for authentication", example = "john.doe@example.com", format = "email", maxLength = 150)
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String email;

    @Schema(
            description = "Account password (8-64 chars, no spaces, must contain uppercase, lowercase, digit, and special character)",
            example = "SecurePass123!",
            minLength = 8,
            maxLength = 64
    )
    @NotBlank(message = "Password is required")
    @StrongPassword
    private String password;
}
