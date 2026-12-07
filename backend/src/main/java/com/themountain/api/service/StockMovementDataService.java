package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ProductReferences;

import com.themountain.api.dto.inventory.FactInventoryTransactionResponse;
import com.themountain.api.dto.inventory.FactStockInRequest;
import com.themountain.api.dto.inventory.FactStockInResponse;
import com.themountain.api.dto.inventory.FactStockOutResponse;
import com.themountain.api.dto.inventory.FactTransferRequest;
import com.themountain.api.dto.inventory.FactTransferResponse;
import com.themountain.api.entity.FactStockIn;
import com.themountain.api.entity.FactTransfer;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactInventoryTransactionRepository;
import com.themountain.api.repository.FactStockInRepository;
import com.themountain.api.repository.FactStockOutRepository;
import com.themountain.api.repository.FactTransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
/** 입고·출고·이동 및 재고 거래 원장 데이터 처리를 담당한다. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockMovementDataService {
    private final FactStockInRepository stockInRepository;
    private final FactStockOutRepository stockOutRepository;
    private final FactTransferRepository transferRepository;
    private final FactInventoryTransactionRepository inventoryTransactionRepository;
    private final StockInService stockInService;
    private final InventoryService inventoryService;
    private final MasterReferences refs;
    private final ProductReferences products;

public Page<FactStockInResponse> listStockIns(Pageable pageable) {
        return ResponseNames.fillPage(stockInRepository.findAll(pageable).map(FactStockInResponse::from));
    }

public Optional<FactStockInResponse> getStockIn(Long id) {
        return ResponseNames.fillOptional(stockInRepository.findById(id).map(FactStockInResponse::from));
    }

@Transactional
    public FactStockInResponse createStockIn(FactStockInRequest request) {
        FactStockIn saved = stockInService.create(request.toEntity());
        return ResponseNames.fillOne(FactStockInResponse.from(saved));
    }

@Transactional
    public void deleteStockIn(Long id) {
        stockInService.delete(id);
    }

public Page<FactStockOutResponse> listStockOuts(Pageable pageable) {
        return ResponseNames.fillPage(stockOutRepository.findAll(pageable).map(FactStockOutResponse::from));
    }

public Optional<FactStockOutResponse> getStockOut(Long id) {
        return ResponseNames.fillOptional(stockOutRepository.findById(id).map(FactStockOutResponse::from));
    }

public Page<FactTransferResponse> listTransfers(Pageable pageable) {
        return ResponseNames.fillPage(transferRepository.findAll(pageable).map(FactTransferResponse::from));
    }

public Optional<FactTransferResponse> getTransfer(Long id) {
        return ResponseNames.fillOptional(transferRepository.findById(id).map(FactTransferResponse::from));
    }

@Transactional
    public FactTransferResponse createTransfer(FactTransferRequest request) {
        products.product(request.getProductId());
        refs.warehouse(request.getFromWarehouseId());
        refs.warehouse(request.getToWarehouseId());
        if (request.getFromWarehouseId().equals(request.getToWarehouseId())) {
            throw BusinessRuleException.badRequest("출발 창고와 도착 창고가 같을 수 없습니다.");
        }
        if (request.getTransferDate() != null && request.getTransferDate().isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("이동일은 오늘 이후로 등록할 수 없습니다.");
        }
        int qty = request.getQty();
        // 같은 상품의 출고·교환·다른 이동과 겹치지 않도록 상품 행을 먼저 잠근 뒤 보유 수량을 검사한다.
        inventoryService.lockProduct(request.getProductId());
        // 이동 대상은 그 창고의 정상 재고에서 주문 예약분을 뺀 수량이다(예약 재고를 빼 가면 출고 시 부족해진다). 반품·불량 상태 재고는 옮기지 않는다.
        long available = inventoryService.getAvailableQtyAt(request.getProductId(), request.getFromWarehouseId());
        if (available < qty) {
            log.warn("[Transfer] 재고 부족 productId={} from={} qty={} 보유={}",
                    request.getProductId(), request.getFromWarehouseId(), qty, Math.max(available, 0L));
            throw BusinessRuleException.badRequest("출발 창고의 재고가 부족합니다. (보유 " + Math.max(available, 0L) + "개)");
        }

        FactTransfer entity = request.toEntity();
        entity.setStatus("완료"); // 원장에 바로 반영하므로 서버가 완료로 고정한다.
        FactTransfer saved = transferRepository.save(entity);
        LocalDateTime now = LocalDateTime.now();
        String refId = String.valueOf(saved.getTransferId());
        inventoryService.recordTxn(saved.getProductId(), saved.getFromWarehouseId(), "이동", -qty,
                InventoryService.INV_NORMAL, "창고이동", refId, now);
        inventoryService.recordTxn(saved.getProductId(), saved.getToWarehouseId(), "이동", qty,
                InventoryService.INV_NORMAL, "창고이동", refId, now);
        inventoryService.syncStatus(saved.getProductId());
        log.info("[Transfer] 창고 이동 transferId={} productId={} from={} to={} qty={}",
                saved.getTransferId(), saved.getProductId(), saved.getFromWarehouseId(), saved.getToWarehouseId(), qty);
        return ResponseNames.fillOne(FactTransferResponse.from(saved));
    }

// 이동 취소: 삭제 대신 반대 부호 원장 2행을 추가하고 상태를 '취소'로 바꾼다. 잠금 순서: 이동 → 상품.
@Transactional
    public FactTransferResponse cancelTransfer(Long transferId) {
        FactTransfer transfer = transferRepository.findByIdForUpdate(transferId)
                .orElseThrow(() -> BusinessRuleException.notFound("창고 이동을 찾을 수 없습니다."));
        if ("취소".equals(transfer.getStatus())) {
            throw BusinessRuleException.badRequest("이미 취소된 이동입니다.");
        }
        int qty = transfer.getQty();
        inventoryService.lockProduct(transfer.getProductId());
        // 도착 창고에서 되돌릴 수량이 남아 있어야 한다(이미 판매·출고·재이동으로 쓰였으면 취소 불가).
        long available = inventoryService.getAvailableQtyAt(transfer.getProductId(), transfer.getToWarehouseId());
        if (available < qty) {
            log.warn("[Transfer] 이동 취소 불가 transferId={} productId={} to={} qty={} 보유={}",
                    transferId, transfer.getProductId(), transfer.getToWarehouseId(), qty, Math.max(available, 0L));
            throw BusinessRuleException.badRequest("도착 창고의 재고가 이미 사용되어 취소할 수 없습니다. 반대 방향 이동을 새로 등록하세요.");
        }
        LocalDateTime now = LocalDateTime.now();
        String refId = String.valueOf(transferId);
        inventoryService.recordTxn(transfer.getProductId(), transfer.getToWarehouseId(), "이동", -qty,
                InventoryService.INV_NORMAL, "창고이동취소", refId, now);
        inventoryService.recordTxn(transfer.getProductId(), transfer.getFromWarehouseId(), "이동", qty,
                InventoryService.INV_NORMAL, "창고이동취소", refId, now);
        transfer.setStatus("취소");
        FactTransfer saved = transferRepository.save(transfer);
        inventoryService.syncStatus(saved.getProductId());
        log.info("[Transfer] 창고 이동 취소 transferId={} productId={} from={} to={} qty={}",
                transferId, saved.getProductId(), saved.getFromWarehouseId(), saved.getToWarehouseId(), qty);
        return ResponseNames.fillOne(FactTransferResponse.from(saved));
    }

public Page<FactInventoryTransactionResponse> listInventoryTransactions(Pageable pageable) {
        return ResponseNames.fillPage(inventoryTransactionRepository.findAll(pageable).map(FactInventoryTransactionResponse::from));
    }

public Optional<FactInventoryTransactionResponse> getInventoryTransaction(Long id) {
        return ResponseNames.fillOptional(inventoryTransactionRepository.findById(id).map(FactInventoryTransactionResponse::from));
    }
}
