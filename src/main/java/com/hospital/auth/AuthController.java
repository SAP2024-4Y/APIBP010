package com.hospital.auth;

import com.hospital.common.DomainException;
import com.hospital.common.ErrorBody;
import com.hospital.common.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Authentication — obtain a JWT bearer token")
public class AuthController {

    private static final String DEMO_USER = "demo";
    private static final String DEMO_PASS = "demo-password";

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    @Operation(
            summary = "Obtain a JWT bearer token",
            description = "**Usage**: Exchange credentials for a JWT token. Include it as"
                    + " 'Authorization: Bearer <token>' on all subsequent requests.\n\n"
                    + "**Actors**: Public")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "JWT token issued"),
        @ApiResponse(responseCode = "401", description = "Invalid username or password",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Invalid credentials\"}"))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (60 req/min per IP)",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"RATE_LIMITED\",\"message\":\"Too many requests\"}"))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INTERNAL_ERROR\",\"message\":\"An unexpected error occurred\"}")))
    })
    public ResponseEntity<AuthResponse> token(@RequestBody AuthRequest request) {
        if (!DEMO_USER.equals(request.username()) || !DEMO_PASS.equals(request.password())) {
            throw new DomainException(ErrorCode.UNAUTHORIZED, "Invalid credentials");
        }
        String token = jwtService.generateToken(DEMO_USER, "USER");
        return ResponseEntity.ok(new AuthResponse(token));
    }
}
