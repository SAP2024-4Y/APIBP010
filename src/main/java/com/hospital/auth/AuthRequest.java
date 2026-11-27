package com.hospital.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Login credentials")
public record AuthRequest(
        @Schema(description = "Username", example = "demo") String username,
        @Schema(description = "Password", example = "demo-password") String password
) {}
