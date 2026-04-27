package com.project.event;

import lombok.Value;

@Value
public class AppointmentBookedEvent {

    Long appointmentId;
    Long customerId;
    Long providerId;
    String timeSlot;
}
