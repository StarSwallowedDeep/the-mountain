package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimHomepageContentRequest {
    @Size(max = 200, message = "eyebrow은(는) 200자 이하여야 합니다.")
    private String eyebrow;

    @Size(max = 1000, message = "title은(는) 1000자 이하여야 합니다.")
    private String title;

    private String description;

    @Size(max = 150, message = "buttonText은(는) 150자 이하여야 합니다.")
    private String buttonText;

    @Size(max = 500, message = "buttonLink은(는) 500자 이하여야 합니다.")
    @Pattern(regexp = "^$|^(/|https?://)\\S*$", message = "버튼 링크는 /로 시작하는 내부 주소이거나 http(s):// 주소여야 합니다.")
    private String buttonLink;

    @Pattern(regexp = "[YN]", message = "visibleYn은(는) Y 또는 N이어야 합니다.")
    private String visibleYn;

    @Size(max = 30, message = "textColor은(는) 30자 이하여야 합니다.")
    @Pattern(regexp = "^$|^#[0-9a-fA-F]{3,8}$|^[a-zA-Z]+$|^rgba?\\([0-9., %]+\\)$", message = "글자 색은 #RRGGBB, 색 이름 또는 rgb() 형식이어야 합니다.")
    private String textColor;

}
