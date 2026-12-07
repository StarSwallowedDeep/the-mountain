package com.themountain.api.dto.inquiry;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReplyRequest {
    @NotBlank(message = "답변 내용을 입력해 주세요.")
    private String reply;
}
