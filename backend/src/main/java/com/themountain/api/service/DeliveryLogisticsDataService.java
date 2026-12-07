package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.service.support.ClaimReasonCodes;
import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ReferenceValidator;

import com.themountain.api.dto.inventory.FactDeliveryExceptionRequest;
import com.themountain.api.dto.inventory.FactDeliveryExceptionResponse;
import com.themountain.api.dto.inventory.FactDeliveryResponse;
import com.themountain.api.dto.inventory.FactDeliveryTrackingResponse;
import com.themountain.api.dto.inventory.FactLogisticsCostRequest;
import com.themountain.api.dto.inventory.FactLogisticsCostResponse;
import com.themountain.api.entity.FactDeliveryException;
import com.themountain.api.entity.FactLogisticsCost;
import com.themountain.api.repository.FactDeliveryExceptionRepository;
import com.themountain.api.repository.FactDeliveryRepository;
import com.themountain.api.repository.FactDeliveryTrackingRepository;
import com.themountain.api.repository.FactLogisticsCostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
/** 배송·배송 추적·배송 예외 및 물류비 데이터 처리를 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeliveryLogisticsDataService {
    private final FactDeliveryRepository deliveryRepository;
    private final FactDeliveryTrackingRepository deliveryTrackingRepository;
    private final FactDeliveryExceptionRepository deliveryExceptionRepository;
    private final FactLogisticsCostRepository logisticsCostRepository;
    private final MasterReferences refs;
    private final ReferenceValidator validator;

public Page<FactDeliveryResponse> listDeliveries(Pageable pageable) {
        return deliveryRepository.findAll(pageable).map(FactDeliveryResponse::from);
    }

public Optional<FactDeliveryResponse> getDelivery(String id) {
        return deliveryRepository.findById(id).map(FactDeliveryResponse::from);
    }

public Page<FactDeliveryTrackingResponse> listDeliveryTracking(Pageable pageable) {
        return deliveryTrackingRepository.findAll(pageable).map(FactDeliveryTrackingResponse::from);
    }

public Optional<FactDeliveryTrackingResponse> getDeliveryTracking(Long id) {
        return deliveryTrackingRepository.findById(id).map(FactDeliveryTrackingResponse::from);
    }

public Page<FactDeliveryExceptionResponse> listDeliveryExceptions(Pageable pageable) {
        return ResponseNames.fillPage(deliveryExceptionRepository.findAll(pageable).map(FactDeliveryExceptionResponse::from));
    }

public Optional<FactDeliveryExceptionResponse> getDeliveryException(Long id) {
        return ResponseNames.fillOptional(deliveryExceptionRepository.findById(id).map(FactDeliveryExceptionResponse::from));
    }

@Transactional
    public FactDeliveryExceptionResponse createDeliveryException(FactDeliveryExceptionRequest request) {
        validator.check(deliveryRepository, request.getDeliveryId(), "배송");
        ClaimReasonCodes.check(request.getClaimReasonCd());
        FactDeliveryException entity = request.toEntity();
        return ResponseNames.fillOne(FactDeliveryExceptionResponse.from(deliveryExceptionRepository.save(entity)));
    }

@Transactional
    public boolean deleteDeliveryException(Long id) {
        return MasterCrudSupport.delete(deliveryExceptionRepository, id);
    }

public Page<FactLogisticsCostResponse> listLogisticsCosts(Pageable pageable) {
        return ResponseNames.fillPage(logisticsCostRepository.findAll(pageable).map(FactLogisticsCostResponse::from));
    }

public Optional<FactLogisticsCostResponse> getLogisticsCost(Long id) {
        return ResponseNames.fillOptional(logisticsCostRepository.findById(id).map(FactLogisticsCostResponse::from));
    }

@Transactional
    public FactLogisticsCostResponse createLogisticsCost(FactLogisticsCostRequest request) {
        refs.warehouse(request.getWarehouseId());
        FactLogisticsCost entity = request.toEntity();
        return ResponseNames.fillOne(FactLogisticsCostResponse.from(logisticsCostRepository.save(entity)));
    }

@Transactional
    public boolean deleteLogisticsCost(Long id) {
        return MasterCrudSupport.delete(logisticsCostRepository, id);
    }
}
