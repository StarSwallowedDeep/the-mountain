package com.themountain.api.dto.hr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimOrganizationRequest {

    @NotBlank(message = "조직명은 필수입니다.")
    private String orgName;

    @NotBlank(message = "조직 레벨은 필수입니다.")
    @Pattern(
            regexp = "^(본부|팀)$",
            message = "조직 레벨은 본부 또는 팀이어야 합니다."
    )
    private String orgLevel;

    // 조직 유형은 고정 선택지가 아닌 일반 텍스트로 관리합니다.
    private String orgType;

    // 본부는 null, 팀은 소속 본부의 숫자형 PK를 전달합니다.
    private Long parentOrgId;
}
