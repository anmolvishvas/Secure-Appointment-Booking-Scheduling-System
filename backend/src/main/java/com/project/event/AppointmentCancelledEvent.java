package com.project.event;

import lombok.Value;

@Value
public class AppointmentCancelledEvent {

    Long appointmentId;
    Long customerId;
    Long providerId;
}
