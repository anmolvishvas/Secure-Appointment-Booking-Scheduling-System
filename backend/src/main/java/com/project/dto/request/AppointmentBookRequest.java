package com.project.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class AppointmentBookRequest {

    @NotNull
    private Long providerId;

    @NotNull
    private LocalDate appointmentDate;

    /** Must match an availability window start, e.g. 09:00 */
    @NotBlank
    private String timeSlot;
}
