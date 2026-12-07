package com.themountain.api.service;

import com.themountain.api.dto.inventory.FactDeliveryExceptionRequest;
import com.themountain.api.dto.inventory.FactDeliveryExceptionResponse;
import com.themountain.api.dto.inventory.FactDeliveryResponse;
import com.themountain.api.dto.inventory.FactDeliveryTrackingResponse;
import com.themountain.api.dto.inventory.FactInventoryTransactionResponse;
import com.themountain.api.dto.inventory.FactLogisticsCostRequest;
import com.themountain.api.dto.inventory.FactLogisticsCostResponse;
import com.themountain.api.dto.inventory.FactStockInRequest;
import com.themountain.api.dto.inventory.FactStockInResponse;
import com.themountain.api.dto.inventory.FactStockOutResponse;
import com.themountain.api.dto.inventory.FactTransferRequest;
import com.themountain.api.dto.inventory.FactTransferResponse;
import com.themountain.api.dto.inventory.SnapInventoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** 재고·배송 데이터 API를 위한 호환 façade. 실제 처리는 리소스별 Service에 위임한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryTransactionDataService {

    private final StockMovementDataService stockMovementDataService;
    private final DeliveryLogisticsDataService deliveryLogisticsDataService;
    private final InventorySnapshotDataService inventorySnapshotDataService;

    public Page<FactStockInResponse> listStockIns(Pageable pageable) {
        return stockMovementDataService.listStockIns(pageable);
    }

    public Optional<FactStockInResponse> getStockIn(Long id) {
        return stockMovementDataService.getStockIn(id);
    }

    @Transactional
    public FactStockInResponse createStockIn(FactStockInRequest request) {
        return stockMovementDataService.createStockIn(request);
    }

    @Transactional
    public void deleteStockIn(Long id) {
        stockMovementDataService.deleteStockIn(id);
    }

    public Page<FactStockOutResponse> listStockOuts(Pageable pageable) {
        return stockMovementDataService.listStockOuts(pageable);
    }

    public Optional<FactStockOutResponse> getStockOut(Long id) {
        return stockMovementDataService.getStockOut(id);
    }

    public Page<FactTransferResponse> listTransfers(Pageable pageable) {
        return stockMovementDataService.listTransfers(pageable);
    }

    public Optional<FactTransferResponse> getTransfer(Long id) {
        return stockMovementDataService.getTransfer(id);
    }

    @Transactional
    public FactTransferResponse createTransfer(FactTransferRequest request) {
        return stockMovementDataService.createTransfer(request);
    }

    @Transactional
    public FactTransferResponse cancelTransfer(Long id) {
        return stockMovementDataService.cancelTransfer(id);
    }

    public Page<FactInventoryTransactionResponse> listInventoryTransactions(Pageable pageable) {
        return stockMovementDataService.listInventoryTransactions(pageable);
    }

    public Optional<FactInventoryTransactionResponse> getInventoryTransaction(Long id) {
        return stockMovementDataService.getInventoryTransaction(id);
    }

    public Page<FactDeliveryResponse> listDeliveries(Pageable pageable) {
        return deliveryLogisticsDataService.listDeliveries(pageable);
    }

    public Optional<FactDeliveryResponse> getDelivery(String id) {
        return deliveryLogisticsDataService.getDelivery(id);
    }

    public Page<FactDeliveryTrackingResponse> listDeliveryTracking(Pageable pageable) {
        return deliveryLogisticsDataService.listDeliveryTracking(pageable);
    }

    public Optional<FactDeliveryTrackingResponse> getDeliveryTracking(Long id) {
        return deliveryLogisticsDataService.getDeliveryTracking(id);
    }

    public Page<FactDeliveryExceptionResponse> listDeliveryExceptions(Pageable pageable) {
        return deliveryLogisticsDataService.listDeliveryExceptions(pageable);
    }

    public Optional<FactDeliveryExceptionResponse> getDeliveryException(Long id) {
        return deliveryLogisticsDataService.getDeliveryException(id);
    }

    @Transactional
    public FactDeliveryExceptionResponse createDeliveryException(FactDeliveryExceptionRequest request) {
        return deliveryLogisticsDataService.createDeliveryException(request);
    }

    @Transactional
    public boolean deleteDeliveryException(Long id) {
        return deliveryLogisticsDataService.deleteDeliveryException(id);
    }

    public Page<FactLogisticsCostResponse> listLogisticsCosts(Pageable pageable) {
        return deliveryLogisticsDataService.listLogisticsCosts(pageable);
    }

    public Optional<FactLogisticsCostResponse> getLogisticsCost(Long id) {
        return deliveryLogisticsDataService.getLogisticsCost(id);
    }

    @Transactional
    public FactLogisticsCostResponse createLogisticsCost(FactLogisticsCostRequest request) {
        return deliveryLogisticsDataService.createLogisticsCost(request);
    }

    @Transactional
    public boolean deleteLogisticsCost(Long id) {
        return deliveryLogisticsDataService.deleteLogisticsCost(id);
    }

    public Page<SnapInventoryResponse> listSnapshots(Pageable pageable) {
        return inventorySnapshotDataService.listSnapshots(pageable);
    }

    public Optional<SnapInventoryResponse> getSnapshot(Long id) {
        return inventorySnapshotDataService.getSnapshot(id);
    }

}
