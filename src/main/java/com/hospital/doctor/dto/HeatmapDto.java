package com.hospital.doctor.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Schema(description = "Doctor availability heatmap for a given ISO week")
public record HeatmapDto(
        @Schema(description = "Doctor ID") UUID doctorId,
        @Schema(description = "ISO 8601 week string", example = "2024-W04") String week,
        @Schema(description = "Map of day name (MON-SUN) to a list of 24 integers"
                + " representing available slot counts per hour (0 = none, >0 = available)")
        Map<String, List<Integer>> grid
) {}
