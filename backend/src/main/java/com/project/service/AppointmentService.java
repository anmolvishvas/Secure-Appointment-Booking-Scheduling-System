package com.project.service;

import com.project.dto.request.AppointmentBookRequest;
import com.project.dto.request.AppointmentRescheduleRequest;
import com.project.dto.request.AppointmentStatusUpdateRequest;
import com.project.dto.response.AppointmentResponse;
import com.project.entity.Appointment;
import com.project.entity.AppointmentStatus;
import com.project.entity.Provider;
import com.project.entity.Role;
import com.project.entity.User;
import com.project.event.AppointmentBookedEvent;
import com.project.event.AppointmentCancelledEvent;
import com.project.exception.BusinessRuleException;
import com.project.exception.ResourceNotFoundException;
import com.project.exception.UnauthorizedOperationException;
import com.project.repository.AppointmentRepository;
import com.project.repository.ProviderRepository;
import com.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final ProviderService providerService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public AppointmentResponse book(AppointmentBookRequest request) {
        User customer = currentUser();
        if (customer.getRole() != Role.CUSTOMER) {
            throw new UnauthorizedOperationException("Only customers can book appointments");
        }
        Provider provider = providerRepository.findById(request.getProviderId())
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        LocalTime slotStart = parseTimeSlot(request.getTimeSlot());
        assertFuture(request.getAppointmentDate(), slotStart);
        providerService.assertSlotAllowed(provider, request.getAppointmentDate(), slotStart);

        Instant now = Instant.now();
        Appointment appt = Appointment.builder()
                .provider(provider)
                .customer(customer)
                .appointmentDate(request.getAppointmentDate())
                .timeSlot(request.getTimeSlot().trim())
                .status(AppointmentStatus.BOOKED)
                .createdAt(now)
                .updatedAt(now)
                .build();
        appt = appointmentRepository.save(appt);
        log.info("Appointment {} booked for provider {} at {} {}",
                appt.getId(), provider.getId(), request.getAppointmentDate(), request.getTimeSlot());
        eventPublisher.publishEvent(new AppointmentBookedEvent(
                appt.getId(), customer.getId(), provider.getId(), request.getTimeSlot()));
        return toResponse(appt);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listMine() {
        User user = currentUser();
        if (user.getRole() == Role.CUSTOMER) {
            return appointmentRepository.findByCustomerOrderByAppointmentDateDescCreatedAtDesc(user)
                    .stream().map(this::toResponse).collect(Collectors.toList());
        }
        if (user.getRole() == Role.PROVIDER) {
            Provider p = providerRepository.findByUser(user)
                    .orElseThrow(() -> new ResourceNotFoundException("Provider profile missing"));
            return appointmentRepository.findByProviderOrderByAppointmentDateDescCreatedAtDesc(p)
                    .stream().map(this::toResponse).collect(Collectors.toList());
        }
        if (user.getRole() == Role.ADMIN) {
            return appointmentRepository.findAllByOrderByAppointmentDateDescCreatedAtDesc()
                    .stream().map(this::toResponse).collect(Collectors.toList());
        }
        throw new UnauthorizedOperationException("Unsupported role");
    }

    @Transactional
    public AppointmentResponse reschedule(Long id, AppointmentRescheduleRequest request) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        User user = currentUser();
        assertCustomerOwnerOrAdmin(user, appt);
        if (appt.getStatus() == AppointmentStatus.COMPLETED || appt.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot reschedule a terminal appointment");
        }
        LocalTime slotStart = parseTimeSlot(request.getTimeSlot());
        assertFuture(request.getAppointmentDate(), slotStart);
        providerService.assertSlotAllowed(appt.getProvider(), request.getAppointmentDate(), slotStart);

        appt.setAppointmentDate(request.getAppointmentDate());
        appt.setTimeSlot(request.getTimeSlot().trim());
        appt.setUpdatedAt(Instant.now());
        appt = appointmentRepository.save(appt);
        log.info("Appointment {} rescheduled", id);
        return toResponse(appt);
    }

    @Transactional
    public AppointmentResponse cancel(Long id) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        User user = currentUser();
        if (user.getRole() == Role.CUSTOMER && !appt.getCustomer().getId().equals(user.getId())) {
            throw new UnauthorizedOperationException("Not your appointment");
        }
        if (user.getRole() == Role.PROVIDER) {
            Provider p = providerRepository.findByUser(user)
                    .orElseThrow(() -> new ResourceNotFoundException("Provider profile missing"));
            if (!appt.getProvider().getId().equals(p.getId())) {
                throw new UnauthorizedOperationException("Not your appointment");
            }
        } else if (user.getRole() != Role.CUSTOMER && user.getRole() != Role.ADMIN) {
            throw new UnauthorizedOperationException("Not allowed");
        }
        if (appt.getStatus() == AppointmentStatus.CANCELLED) {
            return toResponse(appt);
        }
        if (appt.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BusinessRuleException("Cannot cancel a completed appointment");
        }
        appt.setStatus(AppointmentStatus.CANCELLED);
        appt.setUpdatedAt(Instant.now());
        appointmentRepository.save(appt);
        eventPublisher.publishEvent(new AppointmentCancelledEvent(
                appt.getId(), appt.getCustomer().getId(), appt.getProvider().getId()));
        log.info("Appointment {} cancelled", id);
        return toResponse(appt);
    }

    @Transactional
    public AppointmentResponse updateStatus(Long id, AppointmentStatusUpdateRequest request) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        User user = currentUser();
        if (user.getRole() == Role.PROVIDER) {
            Provider p = providerRepository.findByUser(user)
                    .orElseThrow(() -> new ResourceNotFoundException("Provider profile missing"));
            if (!appt.getProvider().getId().equals(p.getId())) {
                throw new UnauthorizedOperationException("Not your appointment");
            }
        } else if (user.getRole() != Role.ADMIN) {
            throw new UnauthorizedOperationException("Only provider or admin can change status");
        }
        AppointmentStatus next = request.getStatus();
        validateTransition(appt.getStatus(), next);
        appt.setStatus(next);
        appt.setUpdatedAt(Instant.now());
        appointmentRepository.save(appt);
        log.info("Appointment {} status -> {}", id, next);
        return toResponse(appt);
    }

    private void validateTransition(AppointmentStatus current, AppointmentStatus next) {
        if (current == AppointmentStatus.CANCELLED || current == AppointmentStatus.COMPLETED) {
            throw new BusinessRuleException("Appointment is already terminal");
        }
        if (next == AppointmentStatus.BOOKED) {
            throw new BusinessRuleException("Invalid status transition");
        }
        if (current == AppointmentStatus.BOOKED && next != AppointmentStatus.CONFIRMED
                && next != AppointmentStatus.CANCELLED) {
            throw new BusinessRuleException("From BOOKED only CONFIRMED or CANCELLED is allowed");
        }
        if (current == AppointmentStatus.CONFIRMED
                && next != AppointmentStatus.COMPLETED && next != AppointmentStatus.CANCELLED) {
            throw new BusinessRuleException("From CONFIRMED only COMPLETED or CANCELLED is allowed");
        }
    }

    private void assertCustomerOwnerOrAdmin(User user, Appointment appt) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.CUSTOMER && appt.getCustomer().getId().equals(user.getId())) {
            return;
        }
        throw new UnauthorizedOperationException("Not your appointment");
    }

    private void assertFuture(LocalDate date, LocalTime slotStart) {
        LocalDateTime start = LocalDateTime.of(date, slotStart);
        if (!start.isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException("Appointment must be in the future");
        }
    }

    private LocalTime parseTimeSlot(String raw) {
        try {
            return LocalTime.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new BusinessRuleException("timeSlot must be HH:mm (24h)");
        }
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AppointmentResponse toResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .providerId(a.getProvider().getId())
                .providerName(a.getProvider().getUser().getFullName())
                .customerId(a.getCustomer().getId())
                .customerName(a.getCustomer().getFullName())
                .appointmentDate(a.getAppointmentDate())
                .timeSlot(a.getTimeSlot())
                .status(a.getStatus())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .version(a.getVersion())
                .build();
    }
}
