package com.hospital.department.dto;

import com.hospital.department.entity.Department;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Department details")
public record DepartmentDto(
        @Schema(description = "Department ID") UUID id,
        @Schema(description = "Department name", example = "Cardiology") String name,
        @Schema(description = "Specialization category", example = "CARDIOLOGY") String category,
        @Schema(description = "Hospital this department belongs to") UUID hospitalId,
        @Schema(description = "Operational status",
                allowableValues = {"ACTIVE", "INACTIVE"}, example = "ACTIVE")
        String status
) {
    public static DepartmentDto from(Department d) {
        return new DepartmentDto(
                d.getId(), d.getName(), d.getCategory(), d.getHospitalId(), d.getStatus());
    }
}
