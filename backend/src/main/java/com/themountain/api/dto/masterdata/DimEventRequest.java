package com.themountain.api.dto.masterdata;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimEventRequest {
    @NotBlank(message = "eventName은(는) 필수입니다.")
    @Size(max = 255, message = "eventName은(는) 255자 이하여야 합니다.")
    private String eventName;

    @NotBlank(message = "eventType은(는) 필수입니다.")
    @Size(max = 255, message = "eventType은(는) 255자 이하여야 합니다.")
    private String eventType;

    @NotNull(message = "startDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate startDate;

    @NotNull(message = "endDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate endDate;

    @Size(max = 255, message = "channelId은(는) 255자 이하여야 합니다.")
    private String channelId;

    private Long promotionId;

    private Long targetCategoryId;

    @Size(max = 500, message = "imageUrl은(는) 500자 이하여야 합니다.")
    private String imageUrl;

    private String description;

    @Size(max = 300, message = "linkUrl은(는) 300자 이하여야 합니다.")
    private String linkUrl;

    @NotBlank(message = "isActive은(는) 필수입니다.")
    @Size(max = 255, message = "isActive은(는) 255자 이하여야 합니다.")
    @Pattern(regexp = "[YN]", message = "활성 여부는 Y 또는 N이어야 합니다.")
    private String isActive = "Y";

}
