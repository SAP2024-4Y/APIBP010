package com.hospital.hospital.dto;

import com.hospital.hospital.entity.HospitalStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request body for updating hospital status")
public record UpdateHospitalStatusRequest(
        @Schema(description = "New status: ACTIVE or INACTIVE", example = "INACTIVE")
        @NotNull HospitalStatus status
) {}
