package com.themountain.api.dto.groupware;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 결재 승인·반려 요청. 반려는 의견이 필수(서비스에서 검사). */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactApprovalActionRequest {
    @Size(max = 5000, message = "의견은 5000자 이내로 입력해주세요.")
    private String comment;
}
