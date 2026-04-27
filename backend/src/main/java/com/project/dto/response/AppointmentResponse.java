package com.project.dto.response;

import com.project.entity.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponse {

    private Long id;
    private Long providerId;
    private String providerName;
    private Long customerId;
    private String customerName;
    private LocalDate appointmentDate;
    private String timeSlot;
    private AppointmentStatus status;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;
}
