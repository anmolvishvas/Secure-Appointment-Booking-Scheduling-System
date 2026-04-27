package com.project.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UserStatusUpdateRequest {

    @NotNull
    private Boolean active;
}
