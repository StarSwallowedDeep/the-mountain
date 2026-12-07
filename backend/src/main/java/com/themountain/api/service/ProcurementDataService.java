package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;


import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ReferenceConsistency;
import com.themountain.api.service.support.ReferenceValidator;

import com.themountain.api.dto.procurement.FactPurchaseInvoiceRequest;
import com.themountain.api.dto.procurement.FactPurchaseInvoiceResponse;
import com.themountain.api.dto.procurement.FactPurchaseOrderItemRequest;
import com.themountain.api.dto.procurement.FactPurchaseOrderItemResponse;
import com.themountain.api.dto.procurement.FactPurchaseOrderRequest;
import com.themountain.api.dto.procurement.FactPurchaseOrderResponse;
import com.themountain.api.dto.procurement.FactPurchaseReceiptRequest;
import com.themountain.api.dto.procurement.FactPurchaseReceiptResponse;
import com.themountain.api.dto.procurement.FactSupplierPaymentRequest;
import com.themountain.api.dto.procurement.FactSupplierPaymentResponse;
import com.themountain.api.dto.procurement.HistSupplierPriceRequest;
import com.themountain.api.dto.procurement.HistSupplierPriceResponse;
import com.themountain.api.entity.FactPurchaseInvoice;
import com.themountain.api.entity.FactPurchaseOrder;
import com.themountain.api.entity.FactPurchaseOrderItem;
import com.themountain.api.entity.FactPurchaseReceipt;
import com.themountain.api.entity.FactSupplierPayment;
import com.themountain.api.entity.HistSupplierPrice;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactAccountsPayableRepository;
import com.themountain.api.repository.FactPurchaseInvoiceRepository;
import com.themountain.api.repository.FactPurchaseOrderItemRepository;
import com.themountain.api.repository.FactPurchaseOrderRepository;
import com.themountain.api.repository.FactPurchaseReceiptRepository;
import com.themountain.api.repository.FactSupplierPaymentRepository;
import com.themountain.api.repository.HistSupplierPriceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/** 구매·발주 API의 조회/등록/삭제 및 DTO 매핑을 담당한다. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProcurementDataService {
    private final FactPurchaseOrderRepository purchaseOrderRepository;
    private final FactPurchaseOrderItemRepository purchaseOrderItemRepository;
    private final FactPurchaseReceiptRepository purchaseReceiptRepository;
    private final FactPurchaseInvoiceRepository purchaseInvoiceRepository;
    private final FactSupplierPaymentRepository supplierPaymentRepository;
    private final FactAccountsPayableRepository accountsPayableRepository;
    private final HistSupplierPriceRepository supplierPriceRepository;
    private final MasterCodeSequenceService codeSequenceService;
    private final MasterReferences refs;
    private final ReferenceValidator validator;
    private final ReferenceConsistency consistency;
    private final InvoicePaymentStatusService invoicePaymentStatus;

    // 구매 주문 상태 값(엔티티 주석: 발주/확정/입고완료/취소)
    private static final String PO_ORDERED = "발주";
    private static final String PO_CONFIRMED = "확정";
    private static final String PO_RECEIVED = "입고완료";
    private static final String PO_CANCELED = "취소";

    public Page<FactPurchaseOrderResponse> listPurchaseOrders(Pageable pageable) {
        return ResponseNames.fillPage(purchaseOrderRepository.findAll(pageable).map(FactPurchaseOrderResponse::from));
    }
    public Optional<FactPurchaseOrderResponse> getPurchaseOrder(String id) {
        return ResponseNames.fillOptional(purchaseOrderRepository.findById(id).map(FactPurchaseOrderResponse::from));
    }
    @Transactional
    public FactPurchaseOrderResponse createPurchaseOrder(FactPurchaseOrderRequest request) {
        refs.supplier(request.getSupplierId());
        FactPurchaseOrder entity = request.toEntity();
        LocalDate businessDate = entity.getOrderDate() != null ? entity.getOrderDate() : LocalDate.now();
        entity.setOrderDate(businessDate);
        entity.setPoId(codeSequenceService.nextDateCode("PO", businessDate));
        LocalDateTime now = LocalDateTime.now();
        if (entity.getCreatedAt() == null) entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setTotalAmount(BigDecimal.ZERO); // 합계는 서버가 관리: 0으로 시작해 품목 등록·삭제 때 재계산
        entity.setStatus(PO_ORDERED); // 상태는 서버가 정한다: 발주로 시작해 확정 버튼·입고 합계로 바뀐다
        return ResponseNames.fillOne(FactPurchaseOrderResponse.from(purchaseOrderRepository.save(entity)));
    }
    @Transactional
    public boolean deletePurchaseOrder(String id) {
        if (!purchaseOrderRepository.existsById(id)) return false;
        if (purchaseReceiptRepository.existsByPoId(id)) {
            throw BusinessRuleException.badRequest("입고가 등록된 구매 주문은 삭제할 수 없습니다. 입고를 먼저 삭제하세요.");
        }
        if (purchaseInvoiceRepository.existsByPoId(id)) {
            throw BusinessRuleException.badRequest("인보이스가 등록된 구매 주문은 삭제할 수 없습니다. 인보이스를 먼저 삭제하세요.");
        }
        purchaseOrderItemRepository.deleteByPoId(id);
        return MasterCrudSupport.delete(purchaseOrderRepository, id);
    }

    // 발주 → 확정 (사람이 정하는 상태라 버튼). 주문 행을 먼저 잠근 뒤 상태를 검사한다.
    @Transactional
    public FactPurchaseOrderResponse confirmPurchaseOrder(String id) {
        FactPurchaseOrder order = lockPurchaseOrder(id);
        if (!PO_ORDERED.equals(order.getStatus())) {
            throw BusinessRuleException.badRequest("발주 상태의 주문만 확정할 수 있습니다.");
        }
        order.setStatus(PO_CONFIRMED);
        purchaseOrderRepository.save(order);
        log.info("구매 주문 확정: poId={}", id);
        return ResponseNames.fillOne(FactPurchaseOrderResponse.from(order));
    }

    // 발주·확정 단계에서만 취소할 수 있다(입고완료·이미 취소는 불가). 입고가 한 건이라도 있으면 취소할 수 없다.
    @Transactional
    public FactPurchaseOrderResponse cancelPurchaseOrder(String id) {
        FactPurchaseOrder order = lockPurchaseOrder(id);
        if (!PO_ORDERED.equals(order.getStatus()) && !PO_CONFIRMED.equals(order.getStatus())) {
            throw BusinessRuleException.badRequest("발주 또는 확정 상태의 주문만 취소할 수 있습니다.");
        }
        if (purchaseReceiptRepository.existsByPoId(id)) {
            throw BusinessRuleException.badRequest("입고가 등록된 주문은 취소할 수 없습니다. 입고를 먼저 삭제하세요.");
        }
        order.setStatus(PO_CANCELED);
        purchaseOrderRepository.save(order);
        log.info("구매 주문 취소: poId={}", id);
        return ResponseNames.fillOne(FactPurchaseOrderResponse.from(order));
    }

    public Page<FactPurchaseOrderItemResponse> listPurchaseOrderItems(Pageable pageable) {
        return ResponseNames.fillPage(purchaseOrderItemRepository.findAll(pageable).map(FactPurchaseOrderItemResponse::from));
    }
    public Optional<FactPurchaseOrderItemResponse> getPurchaseOrderItem(Long id) {
        return ResponseNames.fillOptional(purchaseOrderItemRepository.findById(id).map(FactPurchaseOrderItemResponse::from));
    }
    @Transactional
    public FactPurchaseOrderItemResponse createPurchaseOrderItem(FactPurchaseOrderItemRequest request) {
        validator.check(purchaseOrderRepository, request.getPoId(), "구매 주문");
        refs.material(request.getMaterialId());
        FactPurchaseOrderItem entity = request.toEntity();
        // 금액은 서버가 계산한다(수량 × 단가, 원 단위 반올림)
        entity.setAmount(entity.getQty().multiply(entity.getUnitPrice()).setScale(0, RoundingMode.HALF_UP));
        // 주문 행을 먼저 잠근 뒤 품목 저장·합계 재계산 (동시 등록 시 합계 유실 방지)
        FactPurchaseOrder order = lockPurchaseOrder(entity.getPoId());
        requireItemEditable(order);
        FactPurchaseOrderItem saved = purchaseOrderItemRepository.save(entity);
        recalcTotalAmount(order);
        syncReceiptStatus(order); // 품목 수량이 바뀌면 입고완료 여부도 다시 판단한다
        return ResponseNames.fillOne(FactPurchaseOrderItemResponse.from(saved));
    }
    @Transactional
    public boolean deletePurchaseOrderItem(Long id) {
        Optional<FactPurchaseOrderItem> item = purchaseOrderItemRepository.findById(id);
        if (item.isEmpty()) return false;
        FactPurchaseOrder order = lockPurchaseOrder(item.get().getPoId());
        requireItemEditable(order);
        purchaseOrderItemRepository.deleteById(id);
        purchaseOrderItemRepository.flush(); // SUM 이 삭제를 반영하도록
        BigDecimal orderedAfter = purchaseOrderItemRepository.sumQtyByPoIdAndMaterialId(order.getPoId(), item.get().getMaterialId());
        BigDecimal receivedQty = purchaseReceiptRepository.sumReceivedQtyByPoIdAndMaterialId(order.getPoId(), item.get().getMaterialId());
        if (receivedQty.compareTo(orderedAfter) > 0) {
            throw BusinessRuleException.badRequest("이미 입고된 수량이 있어 이 품목을 삭제할 수 없습니다. (입고 수량 " + receivedQty.stripTrailingZeros().toPlainString() + ")");
        }
        recalcTotalAmount(order);
        syncReceiptStatus(order);
        return true;
    }

    private void requireItemEditable(FactPurchaseOrder order) {
        if (!PO_ORDERED.equals(order.getStatus()) && !PO_CONFIRMED.equals(order.getStatus())) {
            throw BusinessRuleException.badRequest("발주 또는 확정 상태의 주문만 품목을 추가·삭제할 수 있습니다.");
        }
    }

    private FactPurchaseOrder lockPurchaseOrder(String poId) {
        return purchaseOrderRepository.findByIdForUpdate(poId)
                .orElseThrow(() -> BusinessRuleException.notFound("구매 주문을 찾을 수 없습니다."));
    }

    private void recalcTotalAmount(FactPurchaseOrder order) {
        order.setTotalAmount(purchaseOrderItemRepository.sumAmountByPoId(order.getPoId()));
        purchaseOrderRepository.save(order);
        log.info("구매 주문 합계 갱신: poId={}, totalAmount={}", order.getPoId(), order.getTotalAmount());
    }

    // 입고 수량 합계 ≥ 품목 수량 합계이면 입고완료, 미만이면 확정으로 맞춘다(입고 등록·삭제, 품목 변경 때).
    // 입고는 소재별로 발주 수량을 넘지 못하므로 합계가 같아지면 모든 소재가 채워진 것이다.
    // 발주(미확정)·취소 상태는 건드리지 않는다.
    // 호출하는 쪽이 주문 행을 FOR UPDATE 로 잠근 트랜잭션 안에서 부른다.
    private void syncReceiptStatus(FactPurchaseOrder order) {
        String current = order.getStatus();
        if (!PO_CONFIRMED.equals(current) && !PO_RECEIVED.equals(current)) return;
        BigDecimal ordered = purchaseOrderItemRepository.sumQtyByPoId(order.getPoId());
        BigDecimal received = purchaseReceiptRepository.sumReceivedQtyByPoId(order.getPoId());
        boolean done = ordered.signum() > 0 && received.compareTo(ordered) >= 0;
        String next = done ? PO_RECEIVED : PO_CONFIRMED;
        if (next.equals(current)) return;
        order.setStatus(next);
        purchaseOrderRepository.save(order);
        log.info("구매 주문 상태 자동 전환: poId={}, {} -> {}, 품목 수량 {}, 입고 수량 {}",
                order.getPoId(), current, next, ordered, received);
    }

    public Page<FactPurchaseReceiptResponse> listPurchaseReceipts(Pageable pageable) {
        return ResponseNames.fillPage(purchaseReceiptRepository.findAll(pageable).map(FactPurchaseReceiptResponse::from));
    }
    public Optional<FactPurchaseReceiptResponse> getPurchaseReceipt(Long id) {
        return ResponseNames.fillOptional(purchaseReceiptRepository.findById(id).map(FactPurchaseReceiptResponse::from));
    }
    @Transactional
    public FactPurchaseReceiptResponse createPurchaseReceipt(FactPurchaseReceiptRequest request) {
        validator.check(purchaseOrderRepository, request.getPoId(), "구매 주문");
        refs.material(request.getMaterialId());
        refs.warehouse(request.getWarehouseId());
        FactPurchaseReceipt entity = request.toEntity();
        // 주문 행을 먼저 잠근 뒤 검사하고 입고를 저장한다(동시 입고가 수량 합계를 놓치지 않게)
        FactPurchaseOrder order = lockPurchaseOrder(entity.getPoId());
        if (!PO_CONFIRMED.equals(order.getStatus())) {
            throw BusinessRuleException.badRequest("확정된 주문에만 입고를 등록할 수 있습니다.");
        }
        if (entity.getReceivedDate() != null && order.getOrderDate() != null && entity.getReceivedDate().isBefore(order.getOrderDate())) {
            throw BusinessRuleException.badRequest("입고일은 발주일(" + order.getOrderDate() + ") 이후여야 합니다.");
        }
        BigDecimal ordered = purchaseOrderItemRepository.sumQtyByPoIdAndMaterialId(entity.getPoId(), entity.getMaterialId());
        if (ordered.signum() == 0) {
            throw BusinessRuleException.badRequest("이 주문의 품목에 없는 소재는 입고할 수 없습니다.");
        }
        BigDecimal received = purchaseReceiptRepository.sumReceivedQtyByPoIdAndMaterialId(entity.getPoId(), entity.getMaterialId());
        if (received.add(entity.getReceivedQty()).compareTo(ordered) > 0) {
            log.warn("구매 입고 초과 거절: poId={}, materialId={}, 발주 {}, 기입고 {}, 신규 {}",
                    entity.getPoId(), entity.getMaterialId(), ordered, received, entity.getReceivedQty());
            throw BusinessRuleException.badRequest("입고 수량이 발주 수량을 넘을 수 없습니다. (발주 수량 " + ordered.stripTrailingZeros().toPlainString()
                    + ", 기입고 " + received.stripTrailingZeros().toPlainString() + ")");
        }
        FactPurchaseReceipt saved = purchaseReceiptRepository.save(entity);
        purchaseReceiptRepository.flush();
        syncReceiptStatus(order);
        return ResponseNames.fillOne(FactPurchaseReceiptResponse.from(saved));
    }
    @Transactional
    public boolean deletePurchaseReceipt(Long id) {
        Optional<FactPurchaseReceipt> receipt = purchaseReceiptRepository.findById(id);
        if (receipt.isEmpty()) return false;
        FactPurchaseOrder order = purchaseOrderRepository.findByIdForUpdate(receipt.get().getPoId()).orElse(null);
        purchaseReceiptRepository.deleteById(id);
        purchaseReceiptRepository.flush(); // SUM 이 삭제를 반영하도록
        if (order != null) syncReceiptStatus(order);
        return true;
    }

    public Page<FactPurchaseInvoiceResponse> listPurchaseInvoices(Pageable pageable) {
        return ResponseNames.fillPage(purchaseInvoiceRepository.findAll(pageable).map(FactPurchaseInvoiceResponse::from));
    }
    public Optional<FactPurchaseInvoiceResponse> getPurchaseInvoice(String id) {
        return ResponseNames.fillOptional(purchaseInvoiceRepository.findById(id).map(FactPurchaseInvoiceResponse::from));
    }
    @Transactional
    public FactPurchaseInvoiceResponse createPurchaseInvoice(FactPurchaseInvoiceRequest request) {
        validator.check(purchaseOrderRepository, request.getPoId(), "구매 주문");
        refs.supplier(request.getSupplierId());
        consistency.purchaseOrderSupplier(request.getPoId(), request.getSupplierId());
        FactPurchaseInvoice entity = request.toEntity();
        // 주문 행을 잠가 같은 발주의 인보이스가 동시에 등록돼도 합계 검사를 놓치지 않게 한다.
        FactPurchaseOrder po = lockPurchaseOrder(entity.getPoId());
        if (entity.getInvoiceDate() != null && po.getOrderDate() != null && entity.getInvoiceDate().isBefore(po.getOrderDate())) {
            throw BusinessRuleException.badRequest("인보이스 일자는 발주일(" + po.getOrderDate() + ") 이후여야 합니다.");
        }
        BigDecimal invoiced = purchaseInvoiceRepository.sumAmountByPoId(entity.getPoId());
        if (po.getTotalAmount() != null && invoiced.add(entity.getAmount()).compareTo(po.getTotalAmount()) > 0) {
            throw BusinessRuleException.badRequest("같은 발주의 인보이스 합계는 발주 금액을 넘을 수 없습니다. (발주 금액 "
                    + po.getTotalAmount().stripTrailingZeros().toPlainString() + "원, 기존 인보이스 "
                    + invoiced.stripTrailingZeros().toPlainString() + "원)");
        }
        entity.setPaymentStatus(InvoicePaymentStatusService.UNPAID); // 지급 상태는 서버가 정한다: 결제 합계로 지급완료가 된다
        // 원본 번호 필수 검사는 Request @NotBlank 로 이동
        LocalDate invoiceDate = entity.getInvoiceDate() != null ? entity.getInvoiceDate() : LocalDate.now();
        entity.setInvoiceDate(invoiceDate);
        entity.setInvoiceId(codeSequenceService.nextDateCode("PINV", invoiceDate));
        LocalDateTime now = LocalDateTime.now();
        if (entity.getCreatedAt() == null) entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return ResponseNames.fillOne(FactPurchaseInvoiceResponse.from(purchaseInvoiceRepository.save(entity)));
    }
    @Transactional
    public boolean deletePurchaseInvoice(String id) {
        if (!purchaseInvoiceRepository.existsById(id)) return false;
        if (supplierPaymentRepository.existsByInvoiceId(id)) {
            throw BusinessRuleException.badRequest("지급 내역이 있는 구매 인보이스는 삭제할 수 없습니다. 지급을 먼저 삭제하세요.");
        }
        if (accountsPayableRepository.existsByInvoiceId(id)) {
            throw BusinessRuleException.badRequest("매입채무가 연결된 구매 인보이스는 삭제할 수 없습니다. 매입채무를 먼저 삭제하세요.");
        }
        return MasterCrudSupport.delete(purchaseInvoiceRepository, id);
    }

    public Page<FactSupplierPaymentResponse> listSupplierPayments(Pageable pageable) {
        return ResponseNames.fillPage(supplierPaymentRepository.findAll(pageable).map(FactSupplierPaymentResponse::from));
    }
    public Optional<FactSupplierPaymentResponse> getSupplierPayment(Long id) {
        return ResponseNames.fillOptional(supplierPaymentRepository.findById(id).map(FactSupplierPaymentResponse::from));
    }
    @Transactional
    public FactSupplierPaymentResponse createSupplierPayment(FactSupplierPaymentRequest request) {
        validator.check(purchaseInvoiceRepository, request.getInvoiceId(), "구매 인보이스");
        refs.supplier(request.getSupplierId());
        consistency.invoiceSupplier(request.getInvoiceId(), request.getSupplierId());
        if (request.getAmount().signum() <= 0) {
            throw BusinessRuleException.badRequest("지급 금액은 0보다 커야 합니다.");
        }
        if (request.getPaymentDate() != null && request.getPaymentDate().isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("지급일은 오늘 이후로 등록할 수 없습니다.");
        }
        purchaseInvoiceRepository.findById(request.getInvoiceId()).ifPresent(inv -> {
            if (request.getPaymentDate() != null && inv.getInvoiceDate() != null && request.getPaymentDate().isBefore(inv.getInvoiceDate())) {
                throw BusinessRuleException.badRequest("지급일은 인보이스일(" + inv.getInvoiceDate() + ")보다 빠를 수 없습니다.");
            }
        });
        FactSupplierPayment entity = request.toEntity();
        // 인보이스 행을 먼저 잠근 뒤 지급 합계를 검사·저장하고 지급 상태를 맞춘다.
        FactPurchaseInvoice invoice = invoicePaymentStatus.lock(entity.getInvoiceId())
                .orElseThrow(() -> BusinessRuleException.notFound("구매 인보이스를 찾을 수 없습니다."));
        BigDecimal paid = supplierPaymentRepository.sumAmountByInvoiceId(invoice.getInvoiceId());
        if (paid.add(entity.getAmount()).compareTo(invoice.getAmount()) > 0) {
            log.warn("지급 금액 초과: invoiceId={}, 인보이스 금액={}, 기지급={}, 요청={}",
                    invoice.getInvoiceId(), invoice.getAmount(), paid, entity.getAmount());
            throw BusinessRuleException.badRequest("지급 금액이 인보이스 금액을 넘을 수 없습니다.");
        }
        FactSupplierPayment saved = supplierPaymentRepository.save(entity);
        supplierPaymentRepository.flush();
        invoicePaymentStatus.sync(invoice);
        return ResponseNames.fillOne(FactSupplierPaymentResponse.from(saved));
    }
    @Transactional
    public boolean deleteSupplierPayment(Long id) {
        Optional<FactSupplierPayment> payment = supplierPaymentRepository.findById(id);
        if (payment.isEmpty()) return false;
        FactPurchaseInvoice invoice = invoicePaymentStatus.lock(payment.get().getInvoiceId()).orElse(null);
        supplierPaymentRepository.deleteById(id);
        supplierPaymentRepository.flush(); // SUM 이 삭제를 반영하도록
        if (invoice != null) invoicePaymentStatus.sync(invoice);
        return true;
    }

    public Page<HistSupplierPriceResponse> listSupplierPrices(Pageable pageable) {
        return ResponseNames.fillPage(supplierPriceRepository.findAll(pageable).map(HistSupplierPriceResponse::from));
    }
    public Optional<HistSupplierPriceResponse> getSupplierPrice(Long id) {
        return ResponseNames.fillOptional(supplierPriceRepository.findById(id).map(HistSupplierPriceResponse::from));
    }
    @Transactional
    public HistSupplierPriceResponse createSupplierPrice(HistSupplierPriceRequest request) {
        refs.supplier(request.getSupplierId());
        refs.material(request.getMaterialId());
        HistSupplierPrice entity = request.toEntity();
        return ResponseNames.fillOne(HistSupplierPriceResponse.from(supplierPriceRepository.save(entity)));
    }
    @Transactional
    public boolean deleteSupplierPrice(Long id) {
        return MasterCrudSupport.delete(supplierPriceRepository, id);
    }

}
