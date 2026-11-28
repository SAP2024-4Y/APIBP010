package com.hospital.common;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error response body")
public record ErrorBody(
        @Schema(description = "Machine-readable error code", example = "DOCTOR_NOT_FOUND") String error,
        @Schema(description = "Human-readable explanation", example = "No doctor found with that ID") String message
) {}
