package com.project.config;

import com.project.entity.AvailabilitySlot;
import com.project.entity.Provider;
import com.project.entity.Role;
import com.project.entity.User;
import com.project.repository.AvailabilitySlotRepository;
import com.project.repository.ProviderRepository;
import com.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DevDataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProviderRepository providerRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        Instant now = Instant.now();
        String rawPassword = "ChangeMe!123";

        User admin = userRepository.save(User.builder()
                .email("admin@example.com")
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(Role.ADMIN)
                .active(true)
                .fullName("Dev Admin")
                .createdAt(now)
                .updatedAt(now)
                .build());

        User providerUser = userRepository.save(User.builder()
                .email("provider@example.com")
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(Role.PROVIDER)
                .active(true)
                .fullName("Dr. Dev Provider")
                .createdAt(now)
                .updatedAt(now)
                .build());

        Provider provider = providerRepository.save(Provider.builder()
                .user(providerUser)
                .bio("Demo provider for local development.")
                .specialty("General practice")
                .createdAt(now)
                .build());

        userRepository.save(User.builder()
                .email("customer@example.com")
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(Role.CUSTOMER)
                .active(true)
                .fullName("Dev Customer")
                .createdAt(now)
                .updatedAt(now)
                .build());

        LocalDate d1 = LocalDate.now().plusDays(1);
        LocalDate d2 = LocalDate.now().plusDays(2);
        seedDay(provider, d1);
        seedDay(provider, d2);

        log.info("Dev seed users created (password for all: {}). Admin id={}", rawPassword, admin.getId());
    }

    private void seedDay(Provider provider, LocalDate date) {
        availabilitySlotRepository.save(AvailabilitySlot.builder()
                .provider(provider)
                .slotDate(date)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(12, 0))
                .build());
        availabilitySlotRepository.save(AvailabilitySlot.builder()
                .provider(provider)
                .slotDate(date)
                .startTime(LocalTime.of(13, 0))
                .endTime(LocalTime.of(17, 0))
                .build());
    }
}
