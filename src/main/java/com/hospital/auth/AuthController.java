package com.hospital.auth;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Authentication — obtain a JWT bearer token")
public class AuthController {

    private static final Map<String, String[]> USERS = Map.of(
        "demo",   new String[]{"demo-password",   "ADMIN"},
        "aditya",   new String[]{"aditya-password",   "USER"},
        "ahad",     new String[]{"ahad-password",     "USER"},
        "rohit",    new String[]{"rohit-password",    "USER"},
        "saanvi",   new String[]{"saanvi-password",   "ADMIN"},
        "shivodit", new String[]{"shivodit-password", "USER"},
        "vinaya",   new String[]{"vinaya-password",   "ADMIN"}
    );

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    @Operation(summary = "Obtain a JWT bearer token",
            description = "**Usage**: Exchange credentials for a JWT token."
                    + " Include it as 'Authorization: Bearer <token>' on all subsequent requests.\n\n"
                    + "**Actors**: Public")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "JWT token issued"),
        @ApiResponse(responseCode = "401", description = "Invalid username or password",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Invalid credentials\"}")))
    })
    public ResponseEntity<AuthResponse> token(@RequestBody AuthRequest request) {
        String key = request.username() == null ? "" : request.username().toLowerCase();
        String[] entry = USERS.get(key);
        if (entry == null || !entry[0].equals(request.password())) {
            throw new DomainException(ErrorCode.UNAUTHORIZED, "Invalid credentials");
        }
        return ResponseEntity.ok(new AuthResponse(jwtService.generateToken(key, entry[1])));
    }
}
