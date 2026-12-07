package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;

import com.themountain.api.repository.FactStoreDailyRepository;
import com.themountain.api.repository.FactStoreEmployeeScheduleRepository;
import com.themountain.api.repository.FactStoreExpenseRepository;
import com.themountain.api.repository.FactStoreFootfallRepository;
import com.themountain.api.repository.FactStoreTargetRepository;
import com.themountain.api.dto.store.FactStoreDailyRequest;
import com.themountain.api.dto.store.FactStoreDailyResponse;
import com.themountain.api.dto.store.FactStoreEmployeeScheduleRequest;
import com.themountain.api.dto.store.FactStoreEmployeeScheduleResponse;
import com.themountain.api.dto.store.FactStoreExpenseRequest;
import com.themountain.api.dto.store.FactStoreExpenseResponse;
import com.themountain.api.dto.store.FactStoreFootfallRequest;
import com.themountain.api.dto.store.FactStoreFootfallResponse;
import com.themountain.api.dto.store.FactStoreTargetRequest;
import com.themountain.api.dto.store.FactStoreTargetResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/** 매장 운영 데이터의 조회·등록·삭제를 담당한다. 기존 저장 규칙과 타임스탬프 입력 동작을 유지한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreOperationsService {
    private final FactStoreDailyRepository storeDailyRepository;
    private final FactStoreEmployeeScheduleRepository storeEmployeeScheduleRepository;
    private final FactStoreExpenseRepository storeExpenseRepository;
    private final FactStoreFootfallRepository storeFootfallRepository;
    private final FactStoreTargetRepository storeTargetRepository;
    private final MasterReferences refs;

    public Page<FactStoreDailyResponse> listFactStoreDaily(Pageable pageable) {
        return ResponseNames.fillPage(storeDailyRepository.findAll(pageable).map(FactStoreDailyResponse::from));
    }

    public Optional<FactStoreDailyResponse> getFactStoreDaily(Long id) {
        return ResponseNames.fillOptional(storeDailyRepository.findById(id).map(FactStoreDailyResponse::from));
    }

    @Transactional
    public FactStoreDailyResponse createFactStoreDaily(FactStoreDailyRequest request) {
        refs.store(request.getStoreId());
        return ResponseNames.fillOne(FactStoreDailyResponse.from(storeDailyRepository.save(request.toEntity())));
    }

    @Transactional
    public boolean deleteFactStoreDaily(Long id) {
        return MasterCrudSupport.delete(storeDailyRepository, id);
    }

    public Page<FactStoreEmployeeScheduleResponse> listFactStoreEmployeeSchedule(Pageable pageable) {
        return ResponseNames.fillPage(storeEmployeeScheduleRepository.findAll(pageable).map(FactStoreEmployeeScheduleResponse::from));
    }

    public Optional<FactStoreEmployeeScheduleResponse> getFactStoreEmployeeSchedule(Long id) {
        return ResponseNames.fillOptional(storeEmployeeScheduleRepository.findById(id).map(FactStoreEmployeeScheduleResponse::from));
    }

    @Transactional
    public FactStoreEmployeeScheduleResponse createFactStoreEmployeeSchedule(FactStoreEmployeeScheduleRequest request) {
        refs.store(request.getStoreId());
        refs.employee(request.getEmployeeId());
        return ResponseNames.fillOne(FactStoreEmployeeScheduleResponse.from(storeEmployeeScheduleRepository.save(request.toEntity())));
    }

    @Transactional
    public boolean deleteFactStoreEmployeeSchedule(Long id) {
        return MasterCrudSupport.delete(storeEmployeeScheduleRepository, id);
    }

    public Page<FactStoreExpenseResponse> listFactStoreExpense(Pageable pageable) {
        return ResponseNames.fillPage(storeExpenseRepository.findAll(pageable).map(FactStoreExpenseResponse::from));
    }

    public Optional<FactStoreExpenseResponse> getFactStoreExpense(Long id) {
        return ResponseNames.fillOptional(storeExpenseRepository.findById(id).map(FactStoreExpenseResponse::from));
    }

    @Transactional
    public FactStoreExpenseResponse createFactStoreExpense(FactStoreExpenseRequest request) {
        refs.store(request.getStoreId());
        return ResponseNames.fillOne(FactStoreExpenseResponse.from(storeExpenseRepository.save(request.toEntity())));
    }

    @Transactional
    public boolean deleteFactStoreExpense(Long id) {
        return MasterCrudSupport.delete(storeExpenseRepository, id);
    }

    public Page<FactStoreFootfallResponse> listFactStoreFootfall(Pageable pageable) {
        return ResponseNames.fillPage(storeFootfallRepository.findAll(pageable).map(FactStoreFootfallResponse::from));
    }

    public Optional<FactStoreFootfallResponse> getFactStoreFootfall(Long id) {
        return ResponseNames.fillOptional(storeFootfallRepository.findById(id).map(FactStoreFootfallResponse::from));
    }

    @Transactional
    public FactStoreFootfallResponse createFactStoreFootfall(FactStoreFootfallRequest request) {
        refs.store(request.getStoreId());
        return ResponseNames.fillOne(FactStoreFootfallResponse.from(storeFootfallRepository.save(request.toEntity())));
    }

    @Transactional
    public boolean deleteFactStoreFootfall(Long id) {
        return MasterCrudSupport.delete(storeFootfallRepository, id);
    }

    public Page<FactStoreTargetResponse> listFactStoreTarget(Pageable pageable) {
        return ResponseNames.fillPage(storeTargetRepository.findAll(pageable).map(FactStoreTargetResponse::from));
    }

    public Optional<FactStoreTargetResponse> getFactStoreTarget(Long id) {
        return ResponseNames.fillOptional(storeTargetRepository.findById(id).map(FactStoreTargetResponse::from));
    }

    @Transactional
    public FactStoreTargetResponse createFactStoreTarget(FactStoreTargetRequest request) {
        refs.store(request.getStoreId());
        return ResponseNames.fillOne(FactStoreTargetResponse.from(storeTargetRepository.save(request.toEntity())));
    }

    @Transactional
    public boolean deleteFactStoreTarget(Long id) {
        return MasterCrudSupport.delete(storeTargetRepository, id);
    }
}
