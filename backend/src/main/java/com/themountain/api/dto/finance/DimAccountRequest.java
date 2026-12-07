package com.themountain.api.dto.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimAccountRequest {
    @NotBlank(message = "계정명을 입력해 주세요.")
    @Size(max = 255, message = "계정명은 255자 이하여야 합니다.")
    private String accountName;

    @NotBlank(message = "계정 유형을 선택해 주세요.")
    @Pattern(regexp = "자산|부채|자본|수익|매출|비용|ASSET|LIABILITY|EQUITY|REVENUE|REV|EXPENSE|AST|LIA|EQT|GEN|COGS|LABOR|MKT|원가|인건비|마케팅|마케팅비|판관비", message = "계정 유형은 자산, 부채, 자본, 수익, 비용 중 하나여야 합니다.")
    private String accountType;

    @Pattern(regexp = "^(COGS|LABOR|MKT|GEN|원가|인건비|마케팅비?|판관비|기타|기타 비용|GENERAL|영업수익|영업외수익|영업외비용|법인세비용|REV|NOI|NOE|TAX)?$", message = "계정 분류가 올바르지 않습니다.")
    @Size(max = 20, message = "비용 분류는 20자 이하여야 합니다.")
    private String accountCategory;
}
