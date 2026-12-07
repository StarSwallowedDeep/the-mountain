package com.themountain.api.dto.auth;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private String token;
    private String customerId;
    private String email;
    private String name;
    private String grade;
    private Integer point;
}
