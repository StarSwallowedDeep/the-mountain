package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimChannelRequest {
    @NotBlank(message = "channelName은(는) 필수입니다.")
    @Size(max = 255, message = "channelName은(는) 255자 이하여야 합니다.")
    private String channelName;

    @NotBlank(message = "channelType은(는) 필수입니다.")
    @Size(max = 255, message = "channelType은(는) 255자 이하여야 합니다.")
    private String channelType;

    @DecimalMin(value = "0", message = "수수료율은 0 이상이어야 합니다.")
    @DecimalMax(value = "100", message = "수수료율은 100 이하여야 합니다.")
    private BigDecimal commissionRate;

    private Long salesOrgId;

}
