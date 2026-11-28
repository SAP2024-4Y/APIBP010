package com.hospital.hospital.dto;

import com.hospital.common.GeoJsonUtils;
import com.hospital.department.dto.DepartmentDto;
import com.hospital.hospital.entity.Hospital;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(description = "Hospital details")
public record HospitalDto(
        @Schema(description = "Hospital ID") UUID id,
        @Schema(description = "Hospital name", example = "Apollo Hospitals") String name,
        @Schema(description = "Street address", example = "21 Greams Lane, Chennai") String address,
        @Schema(description = "Hospital type",
                allowableValues = {"GENERAL", "SPECIALTY", "CLINIC"}, example = "GENERAL")
        String type,
        @Schema(description = "Operational status",
                allowableValues = {"ACTIVE", "INACTIVE"}, example = "ACTIVE")
        String status,
        @Schema(description = "[longitude, latitude] coordinate pair",
                example = "[80.2785, 13.0604]")
        double[] location,
        @Schema(description = "Departments within this hospital") List<DepartmentDto> departments
) {
    public static HospitalDto from(Hospital h) {
        double[] loc = h.getLocation() != null ? GeoJsonUtils.toGeoJson(h.getLocation()) : null;
        return new HospitalDto(
                h.getId(), h.getName(), h.getAddress(),
                h.getHospitalType().name(), h.getStatus().name(),
                loc, null);
    }

    public static HospitalDto from(Hospital h, List<DepartmentDto> departments) {
        double[] loc = h.getLocation() != null ? GeoJsonUtils.toGeoJson(h.getLocation()) : null;
        return new HospitalDto(
                h.getId(), h.getName(), h.getAddress(),
                h.getHospitalType().name(), h.getStatus().name(),
                loc, departments);
    }
}
