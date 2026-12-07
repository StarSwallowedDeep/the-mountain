package com.themountain.api.dto.inquiry;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InquiryRequest {

    @NotBlank(message = "문의 유형은 필수입니다.")
    private String inquiryType;  // 배송/환불/품질/일반

    @NotBlank(message = "제목을 입력해주세요.")
    @Size(max = 200, message = "제목은 200자 이하로 입력해주세요.")
    private String title;

    @NotBlank(message = "문의 내용을 입력해주세요.")
    private String content;

    private Long orderItemId;
}
