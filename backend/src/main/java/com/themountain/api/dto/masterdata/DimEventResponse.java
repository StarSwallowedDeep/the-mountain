package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimEvent;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DimEventResponse {
    private Long eventId;
    private String eventName;
    private String eventType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String channelId;
    private String channelName;
    private Long promotionId;
    private String promotionName;
    private Long targetCategoryId;
    private String targetCategoryPath;
    private String imageUrl;
    private String description;
    private String linkUrl;
    private String isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimEventResponse from(DimEvent entity) {
        DimEventResponse response = new DimEventResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
