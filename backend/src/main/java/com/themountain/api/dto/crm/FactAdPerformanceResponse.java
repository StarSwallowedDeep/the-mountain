package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactAdPerformance;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactAdPerformance 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactAdPerformanceResponse {
    private Long adPerfId;
    private Long campaignId;
    private String campaignName;
    private LocalDate adDate;
    private Integer impressions;
    private Integer clicks;
    private Integer conversions;
    private BigDecimal spend;
    // 서버가 계산해서 내려주는 값(저장하지 않는다). 분모가 0이면 비어 있다.
    private BigDecimal clickRate;       // 클릭률(%) = 클릭수 ÷ 노출수 × 100
    private BigDecimal conversionRate;  // 전환율(%) = 전환수 ÷ 클릭수 × 100
    private BigDecimal costPerClick;    // 클릭당 비용 = 광고비 ÷ 클릭수
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactAdPerformanceResponse from(FactAdPerformance entity) {
        FactAdPerformanceResponse response = new FactAdPerformanceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        Integer impressions = entity.getImpressions();
        Integer clicks = entity.getClicks();
        Integer conversions = entity.getConversions();
        if (impressions != null && impressions > 0 && clicks != null) {
            response.clickRate = percent(clicks, impressions);
        }
        if (clicks != null && clicks > 0) {
            if (conversions != null) response.conversionRate = percent(conversions, clicks);
            if (entity.getSpend() != null) {
                response.costPerClick = entity.getSpend().divide(BigDecimal.valueOf(clicks), 0, RoundingMode.HALF_UP);
            }
        }
        return response;
    }

    private static BigDecimal percent(int part, int whole) {
        return BigDecimal.valueOf(part).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(whole), 2, RoundingMode.HALF_UP);
    }
}
