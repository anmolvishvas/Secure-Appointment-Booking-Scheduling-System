package com.project.dto.request;

import com.project.entity.AppointmentStatus;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AppointmentStatusUpdateRequest {

    @NotNull
    private AppointmentStatus status;
}
