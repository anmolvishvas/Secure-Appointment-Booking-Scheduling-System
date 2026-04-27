package com.project.repository;

import com.project.entity.AvailabilitySlot;
import com.project.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {

    List<AvailabilitySlot> findByProviderAndSlotDateOrderByStartTimeAsc(Provider provider, LocalDate slotDate);

    List<AvailabilitySlot> findByProviderIdOrderBySlotDateAscStartTimeAsc(Long providerId);
}
