package com.themountain.api.service;

import com.themountain.api.dto.report.StoreSalesCalcResponse;
import com.themountain.api.entity.MartStoreSales;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactSalesRepository;
import com.themountain.api.repository.MartStoreSalesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 매장 매출(mart_store_sales) 일 단위 집계. fact_sales(storeId 있는 오프라인 매출) 기준. */
@Slf4j
@Service
@RequiredArgsConstructor
public class StoreSalesAggregationService {

    private final FactSalesRepository salesRepository;
    private final MartStoreSalesRepository storeSalesRepository;

    /** 같은 날짜 행을 지우고 다시 만든다. 삭제와 입력은 한 트랜잭션이다. */
    @Transactional
    public StoreSalesCalcResponse calculate(LocalDate date) {
        if (date == null) {
            throw BusinessRuleException.badRequest("계산할 날짜(YYYY-MM-DD)가 필요합니다.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("아직 시작되지 않은 날짜는 계산할 수 없습니다.");
        }
        LocalDateTime now = LocalDateTime.now();

        storeSalesRepository.deleteBySaleDate(date);

        List<Object[]> rows = salesRepository.aggregateByStoreAndDate(date);
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] row : rows) {
            BigDecimal salesAmount = (BigDecimal) row[2];

            MartStoreSales mss = new MartStoreSales();
            mss.setStoreId((Long) row[0]);
            mss.setSaleDate(date);
            mss.setSalesAmount(salesAmount);
            mss.setTransactionCount(((Number) row[3]).intValue());
            mss.setCreatedAt(now);
            mss.setUpdatedAt(now);
            storeSalesRepository.save(mss);
            if (salesAmount != null) total = total.add(salesAmount);
        }

        log.info("[StoreSalesAggregation] {} {}건, 매출 합계 {}", date, rows.size(), total);
        return new StoreSalesCalcResponse(date, rows.size(), total);
    }
}