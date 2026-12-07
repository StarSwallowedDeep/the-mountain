package com.themountain.api.dto.finance;
import com.themountain.api.dto.DateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactSales;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 오프라인 매장 판매 등록 요청. 매출액·원가는 서버가 상품 현재 판매가·최신 원가로 계산해 채우므로 클라이언트가 보내지 않는다.
 * 고객은 매장 입력에서 받지 않는다(온라인 주문 판매에만 쓰는 컬럼).
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactSalesRequest {
    @NotBlank(message = "productId은(는) 필수입니다.")
    private String productId;
    @NotBlank(message = "channelId은(는) 필수입니다.")
    private String channelId;
    private Long storeId;
    @NotNull(message = "saleDate은(는) 필수입니다.")
    @DateRange private LocalDate saleDate;
    @NotNull(message = "qty은(는) 필수입니다.")
    @Positive(message = "수량은 1 이상이어야 합니다. (반품 차감은 반품 환불이 자동으로 기록합니다.)")
    private Integer qty;
    private BigDecimal salesAmount; // 서버 계산값(들어온 값은 덮어쓴다)
    private BigDecimal discountAmount; // 서버 계산값(프로모션 할인액, 들어온 값은 덮어쓴다)
    private BigDecimal couponAmount; // 서버 계산값(매장 판매는 항상 0, 들어온 값은 덮어쓴다)
    private BigDecimal costAmount; // 서버 계산값(들어온 값은 덮어쓴다)

    public FactSales toEntity() {
        FactSales entity = new FactSales();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
