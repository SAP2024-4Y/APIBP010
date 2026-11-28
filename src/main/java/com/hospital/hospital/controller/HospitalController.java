package com.hospital.hospital.controller;

import com.hospital.common.ErrorBody;
import com.hospital.hospital.dto.HospitalDto;
import com.hospital.hospital.entity.HospitalStatus;
import com.hospital.hospital.entity.HospitalType;
import com.hospital.hospital.service.HospitalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hospitals")
@Tag(name = "Hospital", description = "Hospital management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class HospitalController {

    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    @GetMapping
    @Operation(summary = "List hospitals with optional filter and cursor pagination")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated list of hospitals"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}")))
    })
    public ResponseEntity<com.hospital.common.ApiResponse<List<HospitalDto>>> list(
            @Parameter(description = "Filter by status. Allowed: ACTIVE, INACTIVE.")
            @RequestParam(required = false) HospitalStatus status,
            @Parameter(description = "Filter by type. Allowed: GENERAL, SPECIALTY, CLINIC.")
            @RequestParam(required = false) HospitalType category,
            @Parameter(description = "Maximum number of results to return (1–100). Default 20.")
            @RequestParam(defaultValue = "20") int limit,
            @Parameter(description = "Opaque cursor from next_cursor in a previous response."
                    + " Omit for the first page.")
            @RequestParam(required = false) String after) {
        return ResponseEntity.ok(hospitalService.list(status, category, limit, after));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find hospitals within a radius of a coordinate")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Hospitals within the given radius"),
        @ApiResponse(responseCode = "400", description = "Invalid coordinate values",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INVALID_COORDINATE\",\"message\":\"latitude out of range (-90..90)\"}"))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}")))
    })
    public ResponseEntity<List<HospitalDto>> nearby(
            @Parameter(description = "Latitude of the centre point (−90 to 90).", example = "12.9716")
            @RequestParam double latitude,
            @Parameter(description = "Longitude of the centre point (−180 to 180).", example = "77.5946")
            @RequestParam double longitude,
            @Parameter(description = "Search radius in kilometres.", example = "10.0")
            @RequestParam("radius_km") double radiusKm) {
        return ResponseEntity.ok(hospitalService.findNearby(latitude, longitude, radiusKm));
    }

    @GetMapping("/search")
    @Operation(summary = "Find hospitals within a bounding box")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Hospitals within the bounding box"),
        @ApiResponse(responseCode = "400", description = "Invalid bounding box coordinates",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INVALID_COORDINATE\",\"message\":\"Bounding box values are invalid\"}"))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}")))
    })
    public ResponseEntity<List<HospitalDto>> search(
            @Parameter(description = "South-west corner latitude.", example = "12.9")
            @RequestParam("min_lat") double minLat,
            @Parameter(description = "South-west corner longitude.", example = "77.5")
            @RequestParam("min_lon") double minLon,
            @Parameter(description = "North-east corner latitude.", example = "13.1")
            @RequestParam("max_lat") double maxLat,
            @Parameter(description = "North-east corner longitude.", example = "77.7")
            @RequestParam("max_lon") double maxLon) {
        return ResponseEntity.ok(hospitalService.findInBox(minLat, minLon, maxLat, maxLon));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a hospital by ID with its departments")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Hospital with all departments"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "404", description = "Hospital not found",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"HOSPITAL_NOT_FOUND\",\"message\":\"No hospital found with that ID\"}")))
    })
    public ResponseEntity<HospitalDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(hospitalService.getById(id));
    }
}
