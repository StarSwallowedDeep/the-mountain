package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimHomepageContent;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimHomepageContentResponse {
    private String sectionCode;
    private String eyebrow;
    private String title;
    private String description;
    private String buttonText;
    private String buttonLink;
    private String imageUrl;
    private String visibleYn;
    private String textColor;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimHomepageContentResponse from(DimHomepageContent entity) {
        DimHomepageContentResponse response = new DimHomepageContentResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
