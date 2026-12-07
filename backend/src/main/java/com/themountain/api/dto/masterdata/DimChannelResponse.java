package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimChannel;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DimChannelResponse {
    private String channelId;
    private String channelName;
    private String channelType;
    private BigDecimal commissionRate;
    private Long salesOrgId;
    private String salesOrgName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimChannelResponse from(DimChannel entity) {
        DimChannelResponse response = new DimChannelResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
