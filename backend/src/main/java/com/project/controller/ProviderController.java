package com.project.controller;

import com.project.dto.response.ProviderResponse;
import com.project.service.ProviderService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/providers")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;

    @GetMapping
    @Operation(summary = "List providers for booking")
    public List<ProviderResponse> list() {
        return providerService.listProviders();
    }
}
