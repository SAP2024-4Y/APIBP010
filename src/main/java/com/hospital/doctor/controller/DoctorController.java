package com.hospital.doctor.controller;

import com.hospital.common.ErrorBody;
import com.hospital.department.dto.DepartmentDto;
import com.hospital.department.service.DepartmentService;
import com.hospital.doctor.dto.DoctorDto;
import com.hospital.doctor.dto.HeatmapDto;
import com.hospital.doctor.entity.DoctorStatus;
import com.hospital.doctor.service.DoctorService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Doctor", description = "Doctor and Department endpoints")
@SecurityRequirement(name = "bearerAuth")
public class DoctorController {

    private final DoctorService doctorService;
    private final DepartmentService departmentService;

    public DoctorController(DoctorService doctorService, DepartmentService departmentService) {
        this.doctorService = doctorService;
        this.departmentService = departmentService;
    }

    @GetMapping("/departments")
    @Operation(
            summary = "List all departments",
            description = "**Usage**: Retrieve all departments across all hospitals."
                    + " Use to populate department filter dropdowns.\n\n"
                    + "**Actors**: ROLE_USER, ROLE_ADMIN")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "All departments across all hospitals"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (60 req/min per IP)",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"RATE_LIMITED\",\"message\":\"Too many requests\"}"))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INTERNAL_ERROR\",\"message\":\"An unexpected error occurred\"}")))
    })
    public ResponseEntity<List<DepartmentDto>> getDepartments() {
        return ResponseEntity.ok(departmentService.findAll());
    }

    @GetMapping("/doctors")
    @Operation(
            summary = "List doctors with filtering, sorting and cursor pagination",
            description = "**Usage**: Paginated list of doctors with optional filters by"
                    + " status, specialization, and fee range.\n\n"
                    + "**Actors**: ROLE_USER, ROLE_ADMIN\n\n"
                    + "**Notes**: Pass next_cursor from a previous response as the after"
                    + " parameter to fetch the next page.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated list of doctors"),
        @ApiResponse(responseCode = "400", description = "Invalid filter or sort parameter",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INVALID_PARAMETER\",\"message\":\"Invalid sort field\"}"))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (60 req/min per IP)",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"RATE_LIMITED\",\"message\":\"Too many requests\"}"))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INTERNAL_ERROR\",\"message\":\"An unexpected error occurred\"}")))
    })
    public ResponseEntity<com.hospital.common.ApiResponse<List<DoctorDto>>> getDoctors(
            @Parameter(description = "Filter by doctor status. Allowed: ACTIVE, ON_LEAVE, INACTIVE.")
            @RequestParam(required = false) DoctorStatus status,
            @Parameter(description = "Filter by specialization category (free-text match).")
            @RequestParam(required = false) String category,
            @Parameter(description = "Minimum consultation fee (inclusive).", example = "500.00")
            @RequestParam(required = false, name = "min_price") BigDecimal minPrice,
            @Parameter(description = "Maximum consultation fee (inclusive).", example = "2000.00")
            @RequestParam(required = false, name = "max_price") BigDecimal maxPrice,
            @Parameter(description = "Field to sort by. Allowed: name, consultationFee.")
            @RequestParam(required = false) String sort,
            @Parameter(description = "Sort direction. Allowed: asc, desc. Default asc.")
            @RequestParam(required = false, defaultValue = "asc") String order,
            @Parameter(description = "Maximum number of results to return (1–100). Default 20.")
            @RequestParam(required = false, defaultValue = "20") int limit,
            @Parameter(description = "Opaque cursor from next_cursor in a previous response."
                    + " Omit for the first page.")
            @RequestParam(required = false) String after) {
        return ResponseEntity.ok(
                doctorService.list(status, category, minPrice, maxPrice, sort, order, limit, after));
    }

    @GetMapping("/doctors/{id}")
    @Operation(
            summary = "Get doctor by ID",
            description = "**Usage**: Retrieve full profile of a doctor including their"
                    + " department and schedule.\n\n"
                    + "**Actors**: ROLE_USER, ROLE_ADMIN")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Doctor details"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "404", description = "Doctor not found",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"DOCTOR_NOT_FOUND\",\"message\":\"No doctor found with that ID\"}"))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (60 req/min per IP)",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"RATE_LIMITED\",\"message\":\"Too many requests\"}"))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INTERNAL_ERROR\",\"message\":\"An unexpected error occurred\"}")))
    })
    public ResponseEntity<DoctorDto> getDoctor(@PathVariable UUID id) {
        return ResponseEntity.ok(doctorService.findById(id));
    }

    @GetMapping("/doctors/{id}/heatmap")
    @Operation(
            summary = "Get doctor availability heatmap for an ISO week",
            description = "**Usage**: Returns a 7x24 grid showing available 30-minute slot counts"
                    + " per hour per weekday for the requested ISO week.\n\n"
                    + "**Actors**: ROLE_USER, ROLE_ADMIN\n\n"
                    + "**Notes**: Use this to render a weekly at-a-glance view before"
                    + " drilling into individual timeslots.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "7x24 availability heatmap for the requested week"),
        @ApiResponse(responseCode = "400", description = "Invalid week format (expected YYYY-Www)",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INVALID_WEEK_FORMAT\",\"message\":\"week must match YYYY-Www\"}"))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "404", description = "Doctor not found",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"DOCTOR_NOT_FOUND\",\"message\":\"No doctor found with that ID\"}"))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (60 req/min per IP)",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"RATE_LIMITED\",\"message\":\"Too many requests\"}"))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INTERNAL_ERROR\",\"message\":\"An unexpected error occurred\"}")))
    })
    public ResponseEntity<HeatmapDto> getHeatmap(
            @PathVariable UUID id,
            @Parameter(description = "ISO 8601 week string. Defaults to the current week when omitted.",
                    example = "2024-W04")
            @RequestParam(defaultValue = "") String week) {
        return ResponseEntity.ok(doctorService.heatmap(id, week));
    }
}
