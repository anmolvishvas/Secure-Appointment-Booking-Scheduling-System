package com.project.service;

import com.project.dto.request.AppointmentBookRequest;
import com.project.entity.Appointment;
import com.project.entity.AppointmentStatus;
import com.project.entity.Provider;
import com.project.entity.Role;
import com.project.entity.User;
import com.project.event.AppointmentBookedEvent;
import com.project.exception.BusinessRuleException;
import com.project.exception.UnauthorizedOperationException;
import com.project.repository.AppointmentRepository;
import com.project.repository.ProviderRepository;
import com.project.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private ProviderRepository providerRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProviderService providerService;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private AppointmentService appointmentService;

    private User customer;
    private User admin;
    private Provider provider;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @BeforeEach
    void setUp() {
        customer = User.builder().id(3L).email("c@x.com").role(Role.CUSTOMER).fullName("C").active(true).build();
        admin = User.builder().id(1L).email("a@x.com").role(Role.ADMIN).fullName("A").active(true).build();
        User pu = User.builder().id(2L).email("p@x.com").role(Role.PROVIDER).fullName("P").active(true).build();
        provider = Provider.builder().id(10L).user(pu).specialty("s").createdAt(Instant.now()).build();
    }

    @Test
    void book_rejectsNonCustomer() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "a@x.com", "x", java.util.Collections.singleton(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        when(userRepository.findByEmail("a@x.com")).thenReturn(Optional.of(admin));

        AppointmentBookRequest req = new AppointmentBookRequest();
        req.setProviderId(10L);
        req.setAppointmentDate(LocalDate.now().plusDays(1));
        req.setTimeSlot("10:00");

        assertThatThrownBy(() -> appointmentService.book(req))
                .isInstanceOf(UnauthorizedOperationException.class);
    }

    @Test
    void book_publishesEventWhenSaved() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "c@x.com", "x", java.util.Collections.singleton(new SimpleGrantedAuthority("ROLE_CUSTOMER"))));
        when(userRepository.findByEmail("c@x.com")).thenReturn(Optional.of(customer));
        when(providerRepository.findById(10L)).thenReturn(Optional.of(provider));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> {
            Appointment a = inv.getArgument(0);
            a.setId(99L);
            a.setVersion(0L);
            a.setCreatedAt(Instant.now());
            a.setUpdatedAt(Instant.now());
            return a;
        });

        AppointmentBookRequest req = new AppointmentBookRequest();
        req.setProviderId(10L);
        req.setAppointmentDate(LocalDate.now().plusDays(1));
        req.setTimeSlot("10:00");

        appointmentService.book(req);

        ArgumentCaptor<AppointmentBookedEvent> cap = ArgumentCaptor.forClass(AppointmentBookedEvent.class);
        verify(eventPublisher).publishEvent(cap.capture());
        verify(providerService).assertSlotAllowed(provider, req.getAppointmentDate(), java.time.LocalTime.of(10, 0));
        org.assertj.core.api.Assertions.assertThat(cap.getValue().getAppointmentId()).isEqualTo(99L);
    }

    @Test
    void updateStatus_invalidTransition() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "p@x.com", "x", java.util.Collections.singleton(new SimpleGrantedAuthority("ROLE_PROVIDER"))));
        User pu = provider.getUser();
        when(userRepository.findByEmail("p@x.com")).thenReturn(Optional.of(pu));
        when(providerRepository.findByUser(pu)).thenReturn(Optional.of(provider));

        Appointment appt = Appointment.builder()
                .id(1L)
                .provider(provider)
                .customer(customer)
                .appointmentDate(LocalDate.now().plusDays(1))
                .timeSlot("10:00")
                .status(AppointmentStatus.BOOKED)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .version(0L)
                .build();
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appt));

        com.project.dto.request.AppointmentStatusUpdateRequest bad = new com.project.dto.request.AppointmentStatusUpdateRequest();
        bad.setStatus(AppointmentStatus.COMPLETED);

        assertThatThrownBy(() -> appointmentService.updateStatus(1L, bad))
                .isInstanceOf(BusinessRuleException.class);
    }
}
