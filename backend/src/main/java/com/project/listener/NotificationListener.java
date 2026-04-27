package com.project.listener;

import com.project.event.AppointmentBookedEvent;
import com.project.event.AppointmentCancelledEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NotificationListener {

    @Async("taskExecutor")
    @EventListener
    public void onBooked(AppointmentBookedEvent event) {
        log.info("[NOTIFY] Appointment {} booked — customer={}, provider={}, slot={}",
                event.getAppointmentId(), event.getCustomerId(), event.getProviderId(), event.getTimeSlot());
    }

    @Async("taskExecutor")
    @EventListener
    public void onCancelled(AppointmentCancelledEvent event) {
        log.info("[NOTIFY] Appointment {} cancelled — customer={}, provider={}",
                event.getAppointmentId(), event.getCustomerId(), event.getProviderId());
    }
}
