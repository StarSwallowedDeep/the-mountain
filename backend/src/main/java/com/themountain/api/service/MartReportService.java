package com.themountain.api.service;

import com.themountain.api.service.support.PageDefaults;
import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.entity.MartProfitLoss;
import com.themountain.api.entity.MartSupplierPerformance;
import com.themountain.api.repository.MartBudgetActualRepository;
import com.themountain.api.repository.MartBudgetVsActualRepository;
import com.themountain.api.repository.MartCustomerSegmentRepository;
import com.themountain.api.repository.MartEventSalesRepository;
import com.themountain.api.repository.MartFactoryPerformanceRepository;
import com.themountain.api.repository.MartProfitLossRepository;
import com.themountain.api.repository.MartQuotaAchievementRepository;
import com.themountain.api.repository.MartSalesRepPerformanceRepository;
import com.themountain.api.repository.MartStoreSalesRepository;
import com.themountain.api.repository.MartSupplierPerformanceRepository;
import com.themountain.api.dto.report.MartBudgetActualResponse;
import com.themountain.api.dto.report.MartBudgetVsActualResponse;
import com.themountain.api.dto.report.MartCustomerSegmentResponse;
import com.themountain.api.dto.report.MartEventSalesResponse;
import com.themountain.api.dto.report.MartFactoryPerformanceResponse;
import com.themountain.api.dto.report.MartProfitLossResponse;
import com.themountain.api.dto.report.MartQuotaAchievementResponse;
import com.themountain.api.dto.report.MartSalesRepPerformanceResponse;
import com.themountain.api.dto.report.MartStoreSalesResponse;
import com.themountain.api.dto.report.MartSupplierPerformanceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/** 통계·리포트 Mart 데이터 조회를 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MartReportService {
    private final MartBudgetActualRepository budgetActualRepository;
    private final MartBudgetVsActualRepository budgetVsActualRepository;
    private final MartCustomerSegmentRepository customerSegmentRepository;
    private final MartEventSalesRepository eventSalesRepository;
    private final MartFactoryPerformanceRepository factoryPerformanceRepository;
    private final MartProfitLossRepository profitLossRepository;
    private final MartQuotaAchievementRepository quotaAchievementRepository;
    private final MartSalesRepPerformanceRepository salesRepPerformanceRepository;
    private final MartStoreSalesRepository storeSalesRepository;
    private final MartSupplierPerformanceRepository supplierPerformanceRepository;

    public Page<MartBudgetActualResponse> listMartBudgetActual(Pageable pageable) {
        return ResponseNames.fillPage(budgetActualRepository.findAll(pageable).map(MartBudgetActualResponse::from));
    }

    public Optional<MartBudgetActualResponse> getMartBudgetActual(Long id) {
        return ResponseNames.fillOptional(budgetActualRepository.findById(id).map(MartBudgetActualResponse::from));
    }

    public Page<MartBudgetVsActualResponse> listMartBudgetVsActual(Pageable pageable) {
        return budgetVsActualRepository.findAll(pageable).map(MartBudgetVsActualResponse::from);
    }

    public Optional<MartBudgetVsActualResponse> getMartBudgetVsActual(Long id) {
        return budgetVsActualRepository.findById(id).map(MartBudgetVsActualResponse::from);
    }

    public Page<MartCustomerSegmentResponse> listMartCustomerSegment(Pageable pageable) {
        return customerSegmentRepository.findAll(pageable).map(MartCustomerSegmentResponse::from);
    }

    public Optional<MartCustomerSegmentResponse> getMartCustomerSegment(Long id) {
        return customerSegmentRepository.findById(id).map(MartCustomerSegmentResponse::from);
    }

    public Page<MartEventSalesResponse> listMartEventSales(Pageable pageable) {
        return ResponseNames.fillPage(eventSalesRepository.findAll(pageable).map(MartEventSalesResponse::from));
    }

    public Optional<MartEventSalesResponse> getMartEventSales(Long id) {
        return ResponseNames.fillOptional(eventSalesRepository.findById(id).map(MartEventSalesResponse::from));
    }

    public Page<MartFactoryPerformanceResponse> listMartFactoryPerformance(Pageable pageable) {
        return ResponseNames.fillPage(factoryPerformanceRepository.findAll(pageable).map(MartFactoryPerformanceResponse::from));
    }

    public Optional<MartFactoryPerformanceResponse> getMartFactoryPerformance(Long id) {
        return ResponseNames.fillOptional(factoryPerformanceRepository.findById(id).map(MartFactoryPerformanceResponse::from));
    }

    public Page<MartProfitLossResponse> listMartProfitLoss(Pageable pageable, String yearMonth, Long orgId) {
        boolean hasMonth = yearMonth != null && !yearMonth.isBlank();
        Page<MartProfitLoss> page;
        if (hasMonth && orgId != null) page = profitLossRepository.findByYearMonthAndOrgId(yearMonth.trim(), orgId, PageDefaults.newestFirst(pageable, "plId"));
        else if (hasMonth) page = profitLossRepository.findByYearMonth(yearMonth.trim(), PageDefaults.newestFirst(pageable, "plId"));
        else if (orgId != null) page = profitLossRepository.findByOrgId(orgId, PageDefaults.newestFirst(pageable, "plId"));
        else page = profitLossRepository.findAll(pageable);
        return ResponseNames.fillPage(page.map(MartProfitLossResponse::from));
    }

    public Optional<MartProfitLossResponse> getMartProfitLoss(Long id) {
        return ResponseNames.fillOptional(profitLossRepository.findById(id).map(MartProfitLossResponse::from));
    }

    public Page<MartQuotaAchievementResponse> listMartQuotaAchievement(Pageable pageable) {
        return ResponseNames.fillPage(quotaAchievementRepository.findAll(pageable).map(MartQuotaAchievementResponse::from));
    }

    public Optional<MartQuotaAchievementResponse> getMartQuotaAchievement(Long id) {
        return ResponseNames.fillOptional(quotaAchievementRepository.findById(id).map(MartQuotaAchievementResponse::from));
    }

    public Page<MartSalesRepPerformanceResponse> listMartSalesRepPerformance(Pageable pageable) {
        return ResponseNames.fillPage(salesRepPerformanceRepository.findAll(pageable).map(MartSalesRepPerformanceResponse::from));
    }

    public Optional<MartSalesRepPerformanceResponse> getMartSalesRepPerformance(Long id) {
        return ResponseNames.fillOptional(salesRepPerformanceRepository.findById(id).map(MartSalesRepPerformanceResponse::from));
    }

    public Page<MartStoreSalesResponse> listMartStoreSales(Pageable pageable) {
        return ResponseNames.fillPage(storeSalesRepository.findAll(pageable).map(MartStoreSalesResponse::from));
    }

    public Optional<MartStoreSalesResponse> getMartStoreSales(Long id) {
        return ResponseNames.fillOptional(storeSalesRepository.findById(id).map(MartStoreSalesResponse::from));
    }

    public Page<MartSupplierPerformanceResponse> listMartSupplierPerformance(Pageable pageable, String yearMonth) {
        Page<MartSupplierPerformance> page = yearMonth != null && !yearMonth.isBlank()
                ? supplierPerformanceRepository.findByYearMonth(yearMonth.trim(), PageDefaults.newestFirst(pageable, "perfId"))
                : supplierPerformanceRepository.findAll(pageable);
        return ResponseNames.fillPage(page.map(MartSupplierPerformanceResponse::from));
    }

    public Optional<MartSupplierPerformanceResponse> getMartSupplierPerformance(Long id) {
        return ResponseNames.fillOptional(supplierPerformanceRepository.findById(id).map(MartSupplierPerformanceResponse::from));
    }
}
