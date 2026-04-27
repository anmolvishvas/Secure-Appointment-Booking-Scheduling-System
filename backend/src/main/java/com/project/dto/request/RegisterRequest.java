package com.project.dto.request;

import com.project.entity.Role;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class RegisterRequest {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8, max = 128)
    private String password;

    @NotBlank
    @Size(max = 120)
    private String fullName;

    /** Registration as CUSTOMER by default; ADMIN creation is server-side only for demo seed. */
    @NotNull
    private Role role;
}
