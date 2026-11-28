package com.hospital.patient.controller;

import com.hospital.appointment.dto.AppointmentDto;
import com.hospital.appointment.service.AppointmentService;
import com.hospital.common.ErrorBody;
import com.hospital.patient.dto.CreatePatientRequest;
import com.hospital.patient.dto.PatientDto;
import com.hospital.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/patients")
@Tag(name = "Patient", description = "Patient management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public PatientController(PatientService patientService, AppointmentService appointmentService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    @Operation(
            summary = "List patients with cursor pagination",
            description = "**Usage**: Paginated list of patients with optional status filter.\n\n"
                    + "**Actors**: ROLE_USER, ROLE_ADMIN\n\n"
                    + "**Notes**: Pass next_cursor from a previous response as the after"
                    + " parameter to fetch the next page.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated list of patients"),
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
    public ResponseEntity<com.hospital.common.ApiResponse<List<PatientDto>>> list(
            @Parameter(description = "Filter by patient status (e.g. ACTIVE)")
            @RequestParam(required = false) String status,
            @Parameter(description = "Maximum number of results to return (1–100). Default 20.")
            @RequestParam(defaultValue = "20") int limit,
            @Parameter(description = "Opaque cursor from next_cursor in a previous response."
                    + " Omit for the first page.")
            @RequestParam(required = false) String after) {
        return ResponseEntity.ok(patientService.list(status, limit, after));
    }

    @PostMapping
    @Operation(
            summary = "Create a new patient (admin only)",
            description = "**Usage**: Register a new patient in the system.\n\n"
                    + "**Actors**: ROLE_ADMIN\n\n"
                    + "**Notes**: Returns 403 for authenticated non-admin callers.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Patient created"),
        @ApiResponse(responseCode = "400", description = "Request body failed validation",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"VALIDATION_ERROR\",\"message\":\"name must not be blank\"}"))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "403", description = "Caller does not have ROLE_ADMIN",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"FORBIDDEN\",\"message\":\"Caller lacks ROLE_ADMIN\"}"))),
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
    public ResponseEntity<PatientDto> create(@Valid @RequestBody CreatePatientRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(patientService.create(req));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get patient by ID with full appointment history",
            description = "**Usage**: Retrieve patient details along with their full"
                    + " appointment history.\n\n"
                    + "**Actors**: ROLE_USER, ROLE_ADMIN")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Patient details with appointment history"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "404", description = "Patient not found",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"PATIENT_NOT_FOUND\",\"message\":\"No patient found with that ID\"}"))),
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
    public ResponseEntity<PatientWithHistoryResponse> getById(@PathVariable UUID id) {
        PatientDto patient = patientService.findById(id);
        List<AppointmentDto> appointments = appointmentService.findByPatient(id);
        return ResponseEntity.ok(new PatientWithHistoryResponse(patient, appointments));
    }

    public record PatientWithHistoryResponse(PatientDto patient, List<AppointmentDto> appointments) {}
}
