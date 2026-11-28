package com.hospital.timeslot.controller;

import com.hospital.common.ErrorBody;
import com.hospital.timeslot.dto.TimeSlotDto;
import com.hospital.timeslot.service.TimeSlotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/doctors")
@Tag(name = "TimeSlot", description = "Doctor timeslot availability endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    public TimeSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    @GetMapping("/{doctorId}/timeslots")
    @Operation(
            summary = "Get timeslots for a doctor on a given date or upcoming week",
            description = "**Usage**: Retrieve available and booked timeslots for a doctor."
                    + " Use before booking to show open slots to the patient.\n\n"
                    + "**Actors**: ROLE_USER, ROLE_ADMIN\n\n"
                    + "**Notes**: Defaults to the upcoming 7 days when no date is supplied.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Available and booked timeslots"),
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
    public ResponseEntity<List<TimeSlotDto>> getTimeslots(
            @PathVariable UUID doctorId,
            @Parameter(description = "Date to filter by (ISO 8601, e.g. 2024-02-15)."
                    + " Returns the upcoming 7 days when omitted.")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(timeSlotService.findByDoctorAndDate(doctorId, date));
    }
}
