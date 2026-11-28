package com.hospital.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "JWT bearer token response")
public record AuthResponse(
        @Schema(description = "JWT token to pass as `Authorization: Bearer <token>`") String token
) {}
