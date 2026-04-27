package com.project.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySlotResponse {

    private Long id;
    private Long providerId;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Long version;
}
