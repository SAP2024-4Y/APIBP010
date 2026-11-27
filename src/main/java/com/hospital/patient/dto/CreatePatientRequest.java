package com.hospital.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

@Schema(description = "Request body for creating a new patient record")
public record CreatePatientRequest(
        @Schema(description = "Full name of the patient", example = "Rahul Verma") @NotBlank String name,
        @Schema(description = "Date of birth (ISO 8601)", example = "1990-06-15") LocalDate dateOfBirth,
        @Schema(description = "Contact phone number", example = "+91-9876543210") String contact,
        @Schema(description = "Email address", example = "rahul.verma@example.com") String email
) {}
