package com.project.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class AppointmentRescheduleRequest {

    @NotNull
    private LocalDate appointmentDate;

    @NotBlank
    private String timeSlot;
}
