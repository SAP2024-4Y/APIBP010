package com.hospital.patient.dto;

import com.hospital.patient.entity.Patient;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Patient details")
public record PatientDto(
        @Schema(description = "Patient ID") UUID id,
        @Schema(description = "Full name", example = "Rahul Verma") String name,
        @Schema(description = "Date of birth", example = "1990-06-15") LocalDate dateOfBirth,
        @Schema(description = "Contact phone number", example = "+91-9876543210") String contact,
        @Schema(description = "Email address", example = "rahul.verma@example.com") String email,
        @Schema(description = "Patient status", allowableValues = {"ACTIVE"}, example = "ACTIVE") String status
) {
    public static PatientDto from(Patient p) {
        return new PatientDto(
                p.getId(),
                p.getName(),
                p.getDateOfBirth(),
                p.getContact(),
                p.getEmail(),
                p.getStatus()
        );
    }
}
