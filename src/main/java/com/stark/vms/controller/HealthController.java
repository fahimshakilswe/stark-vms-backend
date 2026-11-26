package com.stark.vms.controller;

import com.stark.vms.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "Public service health check endpoint")
@SecurityRequirements // Public endpoint does not require a Bearer token
public class HealthController {

    @GetMapping
    @Operation(summary = "Check API health", description = "Returns current operational status of the backend service")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Service is healthy and running")
    })
    public ResponseEntity<ApiResponse<Map<String, String>>> checkHealth() {
        Map<String, String> health = Map.of(
                "status", "UP",
                "service", "stark-vms-backend"
        );
        return ResponseEntity.ok(ApiResponse.success("Service is running", health));
    }
}
