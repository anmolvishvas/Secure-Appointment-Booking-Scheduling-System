package com.project.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class HolidayRequest {

    @NotNull
    private LocalDate holidayDate;
}
