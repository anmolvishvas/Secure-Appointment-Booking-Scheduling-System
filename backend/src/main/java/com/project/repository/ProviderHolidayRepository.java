package com.project.repository;

import com.project.entity.Provider;
import com.project.entity.ProviderHoliday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ProviderHolidayRepository extends JpaRepository<ProviderHoliday, Long> {

    Optional<ProviderHoliday> findByProviderAndHolidayDate(Provider provider, LocalDate holidayDate);
}
