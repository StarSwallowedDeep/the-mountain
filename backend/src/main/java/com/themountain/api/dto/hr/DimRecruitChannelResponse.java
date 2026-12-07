package com.themountain.api.dto.hr;

import com.themountain.api.entity.DimRecruitChannel;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** DimRecruitChannel 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class DimRecruitChannelResponse {
    private String channelId;
    private String channelName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimRecruitChannelResponse from(DimRecruitChannel entity) {
        DimRecruitChannelResponse response = new DimRecruitChannelResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
