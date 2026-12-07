package com.themountain.api.dto.groupware;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/** 결재 문서 기안(등록·수정) 요청. 기안자·조직·문서번호·상태는 서버가 정한다. lines 순서가 결재 단계다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactApprovalRequest {
    @NotBlank(message = "제목을 입력해주세요.")
    @Size(max = 255, message = "제목은 255자 이내로 입력해주세요.")
    private String title;

    @NotBlank(message = "내용을 입력해주세요.")
    @Size(max = 20000, message = "내용은 20000자 이내로 입력해주세요.")
    private String content;

    @NotBlank(message = "결재 유형을 선택해주세요.")
    @Size(max = 255, message = "결재 유형은 255자 이내로 입력해주세요.")
    private String approvalType;

    @Valid
    @Size(max = 5, message = "결재선은 최대 5단계까지 지정할 수 있습니다.")
    private List<Line> lines = new ArrayList<>();

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Line {
        @NotBlank(message = "결재자를 선택해주세요.")
        private String approverId;
    }
}
