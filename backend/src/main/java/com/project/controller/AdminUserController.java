package com.project.controller;

import com.project.dto.request.AdminCreateUserRequest;
import com.project.dto.request.UserStatusUpdateRequest;
import com.project.dto.response.UserResponse;
import com.project.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "List all users")
    public List<UserResponse> list() {
        return userService.listUsers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create user (creates provider row when role is PROVIDER)")
    public UserResponse create(@Valid @RequestBody AdminCreateUserRequest request) {
        return userService.createUserByAdmin(request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Activate or deactivate user")
    public UserResponse status(@PathVariable Long id, @Valid @RequestBody UserStatusUpdateRequest request) {
        return userService.updateStatus(id, request);
    }
}
