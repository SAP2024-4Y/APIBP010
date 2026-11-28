package com.hospital.hospital.dto;

import com.hospital.hospital.entity.HospitalStatus;
import com.hospital.hospital.entity.HospitalType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request body for creating a new hospital")
public record CreateHospitalRequest(
        @Schema(description = "Hospital name", example = "AIIMS Delhi")
        @NotBlank String name,

        @Schema(description = "Full address", example = "Sri Aurobindo Marg, New Delhi 110029")
        String address,

        @Schema(description = "Hospital type: GENERAL, SPECIALTY, or CLINIC", example = "GENERAL")
        @NotNull HospitalType type,

        @Schema(description = "Hospital status: ACTIVE or INACTIVE", example = "ACTIVE")
        @NotNull HospitalStatus status,

        @Schema(description = "Latitude (-90 to 90)", example = "28.6139")
        Double latitude,

        @Schema(description = "Longitude (-180 to 180)", example = "77.2090")
        Double longitude
) {}
