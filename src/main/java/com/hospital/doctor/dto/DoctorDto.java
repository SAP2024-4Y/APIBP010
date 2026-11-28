package com.hospital.doctor.dto;

import com.hospital.common.GeoJsonUtils;
import com.hospital.doctor.entity.Doctor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Doctor details")
public record DoctorDto(
        @Schema(description = "Doctor ID") UUID id,
        @Schema(description = "Full name", example = "Dr. Priya Sharma") String name,
        @Schema(description = "Medical specialization", example = "Cardiology") String specialization,
        @Schema(description = "Consultation fee in INR", example = "800.00") BigDecimal consultationFee,
        @Schema(description = "Availability status",
                allowableValues = {"ACTIVE", "ON_LEAVE", "INACTIVE"}, example = "ACTIVE")
        String status,
        @Schema(description = "Department the doctor belongs to") UUID departmentId,
        @Schema(description = "[longitude, latitude] coordinate pair of the doctor's clinic",
                example = "[77.5946, 12.9716]")
        double[] location
) {
    public static DoctorDto from(Doctor d) {
        double[] loc = d.getLocation() != null ? GeoJsonUtils.toGeoJson(d.getLocation()) : null;
        return new DoctorDto(
                d.getId(),
                d.getName(),
                d.getSpecialization(),
                d.getConsultationFee(),
                d.getStatus().name(),
                d.getDepartmentId(),
                loc
        );
    }
}
