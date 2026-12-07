package com.themountain.api.dto.admin;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateEmployeeResponse {

    private String message;
    private String employeeId;
    private String email;
}
