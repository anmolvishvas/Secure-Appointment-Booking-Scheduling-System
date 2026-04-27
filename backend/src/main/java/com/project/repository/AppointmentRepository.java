package com.project.repository;

import com.project.entity.Appointment;
import com.project.entity.AppointmentStatus;
import com.project.entity.Provider;
import com.project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByCustomerOrderByAppointmentDateDescCreatedAtDesc(User customer);

    List<Appointment> findByProviderOrderByAppointmentDateDescCreatedAtDesc(Provider provider);

    List<Appointment> findByProviderAndStatusOrderByAppointmentDateAsc(Provider provider, AppointmentStatus status);

    List<Appointment> findByCustomer_IdOrderByAppointmentDateDesc(Long customerId);

    List<Appointment> findAllByOrderByAppointmentDateDescCreatedAtDesc();
}
