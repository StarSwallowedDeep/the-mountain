package com.themountain.api.dto.admin;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TerminateEmployeeRequest {
    @NotNull @DateRange(maxFutureDays = 365) private LocalDate resignDate;
    private String reasonCode;
}
