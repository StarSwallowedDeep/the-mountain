package com.themountain.api.dto.report;

import com.themountain.api.entity.MartQuotaAchievement;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartQuotaAchievement 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartQuotaAchievementResponse {
    private Long achievementId;
    private String yearMonth;
    private Long salesOrgId;
    private String salesOrgName;
    private BigDecimal targetAmount;
    private BigDecimal actualAmount;
    private BigDecimal achievementRate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartQuotaAchievementResponse from(MartQuotaAchievement entity) {
        MartQuotaAchievementResponse response = new MartQuotaAchievementResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
