package com.themountain.api.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateProfileRequest {

    @Size(max = 100, message = "이름은 100자 이하여야 합니다.")
    private String name;
    @Size(max = 20, message = "우편번호는 20자 이하여야 합니다.")
    private String zipcode;
    @Size(max = 500, message = "주소는 500자 이하여야 합니다.")
    private String address;
}
