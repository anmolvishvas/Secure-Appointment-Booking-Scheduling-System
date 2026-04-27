package com.project.controller;

import com.project.dto.request.AppointmentBookRequest;
import com.project.dto.request.AppointmentRescheduleRequest;
import com.project.dto.request.AppointmentStatusUpdateRequest;
import com.project.dto.response.AppointmentResponse;
import com.project.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Book appointment (CUSTOMER)")
    public AppointmentResponse book(@Valid @RequestBody AppointmentBookRequest request) {
        return appointmentService.book(request);
    }

    @GetMapping
    @Operation(summary = "List appointments (role-aware: customer / provider / admin)")
    public List<AppointmentResponse> list() {
        return appointmentService.listMine();
    }

    @PatchMapping("/{id}/reschedule")
    @Operation(summary = "Reschedule (customer owner or admin)")
    public AppointmentResponse reschedule(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentRescheduleRequest request) {
        return appointmentService.reschedule(id, request);
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel (customer, owning provider, or admin)")
    public AppointmentResponse cancel(@PathVariable Long id) {
        return appointmentService.cancel(id);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update lifecycle status (provider or admin)")
    public AppointmentResponse status(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentStatusUpdateRequest request) {
        return appointmentService.updateStatus(id, request);
    }
}
