package com.project.service;

import com.project.dto.request.AvailabilitySlotRequest;
import com.project.dto.request.HolidayRequest;
import com.project.dto.response.AvailabilitySlotResponse;
import com.project.dto.response.ProviderResponse;
import com.project.entity.AvailabilitySlot;
import com.project.entity.Provider;
import com.project.entity.ProviderHoliday;
import com.project.entity.Role;
import com.project.entity.User;
import com.project.exception.BusinessRuleException;
import com.project.exception.ResourceNotFoundException;
import com.project.exception.UnauthorizedOperationException;
import com.project.repository.AvailabilitySlotRepository;
import com.project.repository.ProviderHolidayRepository;
import com.project.repository.ProviderRepository;
import com.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final ProviderHolidayRepository holidayRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ProviderResponse> listProviders() {
        return providerRepository.findAllByOrderByIdAsc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AvailabilitySlotResponse addAvailability(AvailabilitySlotRequest request) {
        Provider provider = requireCurrentProvider();
        validateSlotWindow(request.getStartTime(), request.getEndTime());
        List<AvailabilitySlot> existing = availabilitySlotRepository
                .findByProviderAndSlotDateOrderByStartTimeAsc(provider, request.getSlotDate());
        if (hasOverlap(existing, request.getStartTime(), request.getEndTime(), null)) {
            throw new BusinessRuleException("Slot overlaps an existing availability window");
        }
        AvailabilitySlot slot = AvailabilitySlot.builder()
                .provider(provider)
                .slotDate(request.getSlotDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();
        slot = availabilitySlotRepository.save(slot);
        log.info("Provider {} added availability {}", provider.getId(), slot.getId());
        return toSlotResponse(slot);
    }

    @Transactional
    public void deleteAvailability(Long slotId) {
        Provider provider = requireCurrentProvider();
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found"));
        if (!slot.getProvider().getId().equals(provider.getId())) {
            throw new UnauthorizedOperationException("Not your slot");
        }
        availabilitySlotRepository.delete(slot);
        log.info("Deleted availability slot {}", slotId);
    }

    @Transactional
    public void addHoliday(HolidayRequest request) {
        Provider provider = requireCurrentProvider();
        if (holidayRepository.findByProviderAndHolidayDate(provider, request.getHolidayDate()).isPresent()) {
            throw new BusinessRuleException("Holiday already exists for this date");
        }
        holidayRepository.save(ProviderHoliday.builder()
                .provider(provider)
                .holidayDate(request.getHolidayDate())
                .build());
        log.info("Provider {} blocked holiday {}", provider.getId(), request.getHolidayDate());
    }

    @Transactional
    public void deleteHoliday(Long holidayId) {
        Provider provider = requireCurrentProvider();
        ProviderHoliday h = holidayRepository.findById(holidayId)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday not found"));
        if (!h.getProvider().getId().equals(provider.getId())) {
            throw new UnauthorizedOperationException("Not your holiday");
        }
        holidayRepository.delete(h);
    }

    @Transactional(readOnly = true)
    public List<AvailabilitySlotResponse> myAvailability() {
        Provider provider = requireCurrentProvider();
        return availabilitySlotRepository.findByProviderIdOrderBySlotDateAscStartTimeAsc(provider.getId())
                .stream()
                .map(this::toSlotResponse)
                .collect(Collectors.toList());
    }

    private boolean hasOverlap(List<AvailabilitySlot> slots, LocalTime start, LocalTime end, Long excludeId) {
        for (AvailabilitySlot s : slots) {
            if (excludeId != null && excludeId.equals(s.getId())) {
                continue;
            }
            if (intervalsOverlap(s.getStartTime(), s.getEndTime(), start, end)) {
                return true;
            }
        }
        return false;
    }

    static boolean intervalsOverlap(LocalTime aStart, LocalTime aEnd, LocalTime bStart, LocalTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }

    private void validateSlotWindow(LocalTime start, LocalTime end) {
        if (!start.isBefore(end)) {
            throw new BusinessRuleException("startTime must be before endTime");
        }
    }

    private Provider requireCurrentProvider() {
        User user = currentUser();
        if (user.getRole() != Role.PROVIDER) {
            throw new UnauthorizedOperationException("Provider role required");
        }
        return providerRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Provider profile missing"));
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ProviderResponse toResponse(Provider p) {
        User u = p.getUser();
        return ProviderResponse.builder()
                .id(p.getId())
                .userId(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .specialty(p.getSpecialty())
                .bio(p.getBio())
                .build();
    }

    private AvailabilitySlotResponse toSlotResponse(AvailabilitySlot s) {
        return AvailabilitySlotResponse.builder()
                .id(s.getId())
                .providerId(s.getProvider().getId())
                .slotDate(s.getSlotDate())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .version(s.getVersion())
                .build();
    }

    @Transactional(readOnly = true)
    public List<AvailabilitySlotResponse> publicAvailability(Long providerId, LocalDate date) {
        Provider p = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        return availabilitySlotRepository.findByProviderAndSlotDateOrderByStartTimeAsc(p, date)
                .stream()
                .map(this::toSlotResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public boolean isHoliday(Provider provider, LocalDate date) {
        return holidayRepository.findByProviderAndHolidayDate(provider, date).isPresent();
    }

    @Transactional(readOnly = true)
    public void assertSlotAllowed(Provider provider, LocalDate date, LocalTime slotStart) {
        if (isHoliday(provider, date)) {
            throw new BusinessRuleException("Provider is not available on this date (holiday)");
        }
        List<AvailabilitySlot> windows = availabilitySlotRepository
                .findByProviderAndSlotDateOrderByStartTimeAsc(provider, date);
        boolean covered = windows.stream().anyMatch(w ->
                !slotStart.isBefore(w.getStartTime()) && slotStart.isBefore(w.getEndTime()));
        if (!covered) {
            throw new BusinessRuleException("Requested time is outside published availability");
        }
    }
}
