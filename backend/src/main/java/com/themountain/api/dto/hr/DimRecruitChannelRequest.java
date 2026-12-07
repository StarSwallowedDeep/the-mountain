package com.themountain.api.dto.hr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimRecruitChannelRequest {

    @NotBlank(message = "채용 채널명은 필수입니다.")
    private String channelName;
}
