package com.project.controller;

import com.project.dto.request.AvailabilitySlotRequest;
import com.project.dto.request.HolidayRequest;
import com.project.dto.response.AvailabilitySlotResponse;
import com.project.service.ProviderService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProviderAvailabilityController {

    private final ProviderService providerService;

    @GetMapping("/providers/{providerId}/availability")
    @Operation(summary = "Public availability for a provider on a date")
    public List<AvailabilitySlotResponse> publicSlots(
            @PathVariable Long providerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return providerService.publicAvailability(providerId, date);
    }

    @PostMapping("/provider/availability/slots")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "PROVIDER: add availability window")
    public AvailabilitySlotResponse addSlot(@Valid @RequestBody AvailabilitySlotRequest request) {
        return providerService.addAvailability(request);
    }

    @DeleteMapping("/provider/availability/slots/{slotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "PROVIDER: remove availability window")
    public void deleteSlot(@PathVariable Long slotId) {
        providerService.deleteAvailability(slotId);
    }

    @GetMapping("/provider/availability")
    @Operation(summary = "PROVIDER: list own availability")
    public List<AvailabilitySlotResponse> mySlots() {
        return providerService.myAvailability();
    }

    @PostMapping("/provider/holidays")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "PROVIDER: block a holiday date")
    public void addHoliday(@Valid @RequestBody HolidayRequest request) {
        providerService.addHoliday(request);
    }

    @DeleteMapping("/provider/holidays/{holidayId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "PROVIDER: remove holiday block")
    public void deleteHoliday(@PathVariable Long holidayId) {
        providerService.deleteHoliday(holidayId);
    }
}
