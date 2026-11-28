package com.hospital.appointment.controller;

import com.hospital.appointment.dto.AppointmentDto;
import com.hospital.appointment.dto.BookAppointmentRequest;
import com.hospital.appointment.dto.RescheduleAppointmentRequest;
import com.hospital.appointment.service.AppointmentService;
import com.hospital.common.ErrorBody;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Appointment", description = "Appointment booking and management endpoints")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/doctors/{doctorId}/appointments")
    @Operation(summary = "Calendar API: list appointments for a doctor in a time window")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Appointments within the requested window"),
        @ApiResponse(responseCode = "400", description = "Invalid date range (ends_at before starts_at)",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"INVALID_DATE_RANGE\",\"message\":\"ends_at must be after starts_at\"}"))),
        @ApiResponse(responseCode = "404", description = "Doctor not found",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"DOCTOR_NOT_FOUND\",\"message\":\"No doctor found with that ID\"}")))
    })
    public ResponseEntity<List<AppointmentDto>> getByDoctorAndWindow(
            @PathVariable UUID doctorId,
            @Parameter(description = "Window start (ISO 8601). Defaults to now when omitted.")
            @RequestParam(name = "starts_at", required = false) OffsetDateTime startsAt,
            @Parameter(description = "Window end (ISO 8601). Defaults to starts_at + 7 days when omitted.")
            @RequestParam(name = "ends_at", required = false) OffsetDateTime endsAt) {
        return ResponseEntity.ok(appointmentService.findByDoctorAndWindow(doctorId, startsAt, endsAt));
    }

    @PostMapping("/appointments")
    @Operation(summary = "Book an appointment", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Appointment booked"),
        @ApiResponse(responseCode = "400", description = "Request body failed validation",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"VALIDATION_ERROR\",\"message\":\"doctorId must not be null\"}"))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "404", description = "Doctor or patient not found",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"DOCTOR_NOT_FOUND\",\"message\":\"Doctor or patient not found\"}"))),
        @ApiResponse(responseCode = "409", description = "Appointment conflict or time slot already booked",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"APPOINTMENT_CONFLICT\",\"message\":\"Time slot already booked\"}"))),
        @ApiResponse(responseCode = "422",
            description = "Outside working hours or minimum buffer between appointments violated",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"OUTSIDE_WORKING_HOURS\",\"message\":\"Outside doctor working hours\"}")))
    })
    public ResponseEntity<AppointmentDto> book(@Valid @RequestBody BookAppointmentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.book(req));
    }

    @PutMapping("/appointments/{id}")
    @Operation(summary = "Reschedule an appointment", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Appointment rescheduled"),
        @ApiResponse(responseCode = "400", description = "Request body failed validation",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"VALIDATION_ERROR\",\"message\":\"startsAt must not be null\"}"))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "404", description = "Appointment not found",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"APPOINTMENT_NOT_FOUND\",\"message\":\"No appointment with that ID\"}"))),
        @ApiResponse(responseCode = "409", description = "New time slot conflicts with an existing appointment",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"APPOINTMENT_CONFLICT\",\"message\":\"New slot conflicts with existing\"}"))),
        @ApiResponse(responseCode = "422", description = "Outside working hours or minimum buffer violated",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"OUTSIDE_WORKING_HOURS\",\"message\":\"Outside doctor working hours\"}")))
    })
    public ResponseEntity<AppointmentDto> reschedule(
            @PathVariable UUID id,
            @Valid @RequestBody RescheduleAppointmentRequest req) {
        return ResponseEntity.ok(appointmentService.reschedule(id, req));
    }

    @DeleteMapping("/appointments/{id}")
    @Operation(summary = "Cancel an appointment", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Appointment cancelled"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT\"}"))),
        @ApiResponse(responseCode = "404", description = "Appointment not found",
            content = @Content(
                schema = @Schema(implementation = ErrorBody.class),
                examples = @ExampleObject(
                    value = "{\"error\":\"APPOINTMENT_NOT_FOUND\",\"message\":\"No appointment with that ID\"}")))
    })
    public ResponseEntity<AppointmentDto> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(appointmentService.cancel(id));
    }
}
