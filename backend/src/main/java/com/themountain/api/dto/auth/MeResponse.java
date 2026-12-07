package com.themountain.api.dto.auth;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class MeResponse {

    private String customerId;
    private String email;
    private String name;
    private String gender;
    private LocalDate birthDate;
    private String zipcode;
    private String address;
    private String grade;
    private String dormancyYn;
    private Integer point;
}
