package com.themountain.api.service;

import com.themountain.api.service.support.CostAmounts;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.PageDefaults;
import com.themountain.api.service.support.ProductReferences;
import com.themountain.api.service.support.ReferenceValidator;
import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.service.support.MasterCrudSupport;

import com.themountain.api.dto.production.FactMaterialIssueRequest;
import com.themountain.api.dto.production.FactMaterialIssueResponse;
import com.themountain.api.dto.production.FactMaterialReturnRequest;
import com.themountain.api.dto.production.FactMaterialReturnResponse;
import com.themountain.api.dto.production.FactProductionCostRequest;
import com.themountain.api.dto.production.FactProductionCostResponse;
import com.themountain.api.dto.production.FactProductionDefectRequest;
import com.themountain.api.dto.production.FactProductionDefectResponse;
import com.themountain.api.dto.production.FactProductionLotRequest;
import com.themountain.api.dto.production.FactProductionLotResponse;
import com.themountain.api.dto.production.FactProductionOrderRequest;
import com.themountain.api.dto.production.FactProductionOrderResponse;
import com.themountain.api.dto.production.FactProductionPlanRequest;
import com.themountain.api.dto.production.FactProductionPlanResponse;
import com.themountain.api.entity.FactMaterialIssue;
import com.themountain.api.entity.FactMaterialReturn;
import com.themountain.api.entity.FactProductionCost;
import com.themountain.api.entity.FactProductionDefect;
import com.themountain.api.entity.FactProductionLot;
import com.themountain.api.entity.FactProductionOrder;
import com.themountain.api.entity.FactProductionPlan;
import com.themountain.api.entity.FactQualityInspection;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactMaterialIssueRepository;
import com.themountain.api.repository.FactMaterialReturnRepository;
import com.themountain.api.repository.FactProductionCostRepository;
import com.themountain.api.repository.FactProductionDefectRepository;
import com.themountain.api.repository.FactProductionLotRepository;
import com.themountain.api.repository.FactProductionOrderRepository;
import com.themountain.api.repository.FactProductionPlanRepository;
import com.themountain.api.repository.FactQualityInspectionRepository;
import com.themountain.api.repository.FactStockInRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/** 생산 계획·지시·LOT·불량·원가 데이터의 DTO 매핑과 영속화를 담당한다. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionDataService {
    // 생산 주문 상태 값(엔티티 주석: 지시/진행중/완료/취소)
    private static final String ORDER_INSTRUCTED = "지시";
    private static final String ORDER_IN_PROGRESS = "진행중";
    private static final String ORDER_COMPLETED = "완료";
    private static final String ORDER_CANCELED = "취소";

    private final FactProductionPlanRepository planRepository;
    private final FactProductionOrderRepository orderRepository;
    private final FactProductionLotRepository lotRepository;
    private final FactProductionDefectRepository defectRepository;
    private final FactQualityInspectionRepository inspectionRepository;
    private final FactProductionCostRepository costRepository;
    private final FactMaterialIssueRepository materialIssueRepository;
    private final FactMaterialReturnRepository materialReturnRepository;
    private final FactStockInRepository stockInRepository;
    private final MasterCodeSequenceService codeSequenceService;
    private final MasterReferences refs;
    private final ProductReferences products;
    private final ReferenceValidator validator;

    public Page<FactProductionPlanResponse> listPlans(Pageable pageable) {
        return ResponseNames.fillPage(planRepository.findAll(pageable).map(FactProductionPlanResponse::from));
    }
    public Optional<FactProductionPlanResponse> getPlan(Long id) {
        return ResponseNames.fillOptional(planRepository.findById(id).map(FactProductionPlanResponse::from));
    }
    @Transactional
    public FactProductionPlanResponse createPlan(FactProductionPlanRequest request) {
        products.product(request.getProductId());
        refs.factory(request.getFactoryId());
        FactProductionPlan entity = request.toEntity();
        return ResponseNames.fillOne(FactProductionPlanResponse.from(planRepository.save(entity)));
    }
    @Transactional
    public boolean deletePlan(Long id) {
        return MasterCrudSupport.delete(planRepository, id);
    }

    public Page<FactProductionOrderResponse> listOrders(Pageable pageable) {
        return ResponseNames.fillPage(orderRepository.findAll(pageable).map(FactProductionOrderResponse::from));
    }
    public Optional<FactProductionOrderResponse> getOrder(String id) {
        return ResponseNames.fillOptional(orderRepository.findById(id).map(FactProductionOrderResponse::from));
    }
    @Transactional
    public FactProductionOrderResponse createOrder(FactProductionOrderRequest request) {
        products.product(request.getProductId());
        refs.factory(request.getFactoryId());
        FactProductionOrder entity = request.toEntity();
        LocalDate businessDate = entity.getOrderDate() != null ? entity.getOrderDate() : LocalDate.now();
        entity.setOrderDate(businessDate);
        if (entity.getDueDate() != null && entity.getDueDate().isBefore(businessDate)) {
            throw BusinessRuleException.badRequest("납기일은 주문일보다 빠를 수 없습니다.");
        }
        entity.setProdOrderId(codeSequenceService.nextDateCode("MO", businessDate));
        entity.setStatus(ORDER_INSTRUCTED); // 상태는 서버가 정한다: 지시로 시작해 LOT 등록·완료와 취소 버튼으로 바뀐다
        LocalDateTime now = LocalDateTime.now();
        if (entity.getCreatedAt() == null) entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return ResponseNames.fillOne(FactProductionOrderResponse.from(orderRepository.save(entity)));
    }
    @Transactional
    public boolean deleteOrder(String id) {
        if (lotRepository.existsByProdOrderId(id) || stockInRepository.existsByProdOrderId(id)) {
            throw BusinessRuleException.badRequest("LOT 또는 입고 내역이 있는 생산 주문은 삭제할 수 없습니다.");
        }
        return MasterCrudSupport.delete(orderRepository, id);
    }

    // 취소(사람이 정하는 상태라 버튼): 지시·진행중에서만, 완료된 LOT 가 하나라도 있으면 불가. 주문 행을 먼저 잠근다.
    @Transactional
    public FactProductionOrderResponse cancelOrder(String id) {
        FactProductionOrder order = orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> BusinessRuleException.notFound("생산 주문을 찾을 수 없습니다."));
        if (!ORDER_INSTRUCTED.equals(order.getStatus()) && !ORDER_IN_PROGRESS.equals(order.getStatus())) {
            throw BusinessRuleException.badRequest("지시 또는 진행중 상태의 생산 주문만 취소할 수 있습니다.");
        }
        if (lotRepository.existsByProdOrderIdAndEndDateIsNotNull(id)) {
            throw BusinessRuleException.badRequest("완료된 LOT가 있는 생산 주문은 취소할 수 없습니다.");
        }
        order.setStatus(ORDER_CANCELED);
        FactProductionOrder saved = orderRepository.save(order);
        log.info("[Production] 생산 주문 취소 prodOrderId={}", id);
        return ResponseNames.fillOne(FactProductionOrderResponse.from(saved));
    }

    // completed: true=완료(endDate 있음), false=진행 중(endDate 없음), null=전체
    public Page<FactProductionLotResponse> listLots(Pageable pageable, Boolean completed) {
        Page<FactProductionLot> page = completed == null ? lotRepository.findAll(pageable)
                : completed ? lotRepository.findByEndDateIsNotNull(PageDefaults.newestFirst(pageable, "lotId"))
                : lotRepository.findByEndDateIsNull(PageDefaults.newestFirst(pageable, "lotId"));
        return page.map(FactProductionLotResponse::from);
    }
    public Optional<FactProductionLotResponse> getLot(String id) {
        return lotRepository.findById(id).map(FactProductionLotResponse::from);
    }
    @Transactional
    public FactProductionLotResponse createLot(FactProductionLotRequest request) {
        validator.check(orderRepository, request.getProdOrderId(), "생산 지시");
        // 주문 행을 먼저 잠근 뒤 상태를 검사하고, 첫 LOT 이면 진행중으로 바꾼다.
        FactProductionOrder order = orderRepository.findByIdForUpdate(request.getProdOrderId())
                .orElseThrow(() -> BusinessRuleException.badRequest("선택한 생산 지시를 찾을 수 없습니다."));
        if (!ORDER_INSTRUCTED.equals(order.getStatus()) && !ORDER_IN_PROGRESS.equals(order.getStatus())) {
            throw BusinessRuleException.badRequest("완료되었거나 취소된 생산 주문에는 LOT를 등록할 수 없습니다.");
        }
        long registered = lotRepository.sumLotQtyByProdOrderId(order.getProdOrderId());
        if (registered + request.getLotQty() > order.getOrderQty()) {
            log.warn("[Production] LOT 수량 초과 거절 prodOrderId={} 주문 수량={} 기등록={} 신규={}",
                    order.getProdOrderId(), order.getOrderQty(), registered, request.getLotQty());
            throw BusinessRuleException.badRequest("LOT 수량의 합이 생산 주문 수량을 넘을 수 없습니다. (주문 수량 " + order.getOrderQty()
                    + "개, 등록된 LOT " + registered + "개)");
        }
        FactProductionLot entity = request.toEntity();
        LocalDate businessDate = entity.getStartDate() != null ? entity.getStartDate() : LocalDate.now();
        entity.setStartDate(businessDate);
        if (businessDate.isBefore(order.getOrderDate())) {
            throw BusinessRuleException.badRequest("LOT 시작일은 생산 주문일(" + order.getOrderDate() + ")보다 빠를 수 없습니다.");
        }
        if (businessDate.isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("LOT 시작일은 오늘 이후로 정할 수 없습니다.");
        }
        entity.setLotId(codeSequenceService.nextDateCode("LOT", businessDate));
        LocalDateTime now = LocalDateTime.now();
        if (entity.getCreatedAt() == null) entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        FactProductionLot saved = lotRepository.save(entity);
        if (ORDER_INSTRUCTED.equals(order.getStatus())) {
            order.setStatus(ORDER_IN_PROGRESS);
            orderRepository.save(order);
            log.info("[Production] 생산 주문 진행중 전환 prodOrderId={} lotId={}", order.getProdOrderId(), saved.getLotId());
        }
        return FactProductionLotResponse.from(saved);
    }
    // 완료 처리: 완료일을 오늘(서버 KST)로 기록한다. 이미 완료된 LOT 은 다시 처리하지 않는다.
    @Transactional
    public FactProductionLotResponse completeLot(String lotId) {
        FactProductionLot found = lotRepository.findById(lotId)
                .orElseThrow(() -> BusinessRuleException.notFound("생산 LOT를 찾을 수 없습니다."));
        // 주문 → LOT 순서로 잠근 뒤 상태를 검사한다(주문 상태 전환과 직렬화).
        FactProductionOrder order = orderRepository.findByIdForUpdate(found.getProdOrderId()).orElse(null);
        FactProductionLot lot = lotRepository.findByIdForUpdate(lotId)
                .orElseThrow(() -> BusinessRuleException.notFound("생산 LOT를 찾을 수 없습니다."));
        if (lot.getEndDate() != null) {
            throw BusinessRuleException.badRequest("이미 완료된 LOT입니다.");
        }
        if (order != null && ORDER_CANCELED.equals(order.getStatus())) {
            throw BusinessRuleException.badRequest("취소된 생산 주문의 LOT는 완료 처리할 수 없습니다.");
        }
        lot.setEndDate(LocalDate.now());
        FactProductionLot saved = lotRepository.save(lot);
        lotRepository.flush(); // 아래 집계가 방금 완료한 LOT 를 반영하도록
        log.info("[Production] LOT 완료 처리 lotId={}", lotId);
        if (order != null) completeOrderIfDone(order);
        return FactProductionLotResponse.from(saved);
    }

    // 완료 판정: 모든 LOT 가 완료이고 LOT 수량 합이 주문 수량과 같을 때만 완료로 한다(LOT 합이 주문 수량을 넘을 수 없다).
    // LOT 가 모두 끝났어도 합이 주문 수량에 모자라면 아직 만들 LOT 가 남은 것이므로 진행중으로 둔다.
    private void completeOrderIfDone(FactProductionOrder order) {
        if (!ORDER_IN_PROGRESS.equals(order.getStatus()) && !ORDER_INSTRUCTED.equals(order.getStatus())) return;
        String id = order.getProdOrderId();
        if (lotRepository.countByProdOrderIdAndEndDateIsNull(id) > 0) return;
        long lotTotal = lotRepository.sumLotQtyByProdOrderId(id);
        if (lotTotal < order.getOrderQty()) return;
        order.setStatus(ORDER_COMPLETED);
        orderRepository.save(order);
        log.info("[Production] 생산 주문 완료 전환 prodOrderId={} LOT 수량 합={} 주문 수량={}", id, lotTotal, order.getOrderQty());
    }

    @Transactional
    public boolean deleteLot(String id) {
        FactProductionLot lot = lotRepository.findById(id).orElse(null);
        if (lot == null) return false;
        FactProductionOrder order = orderRepository.findByIdForUpdate(lot.getProdOrderId()).orElse(null);
        lotRepository.findByIdForUpdate(id);
        if (inspectionRepository.existsByLotId(id) || defectRepository.existsByLotId(id)
                || materialIssueRepository.existsByLotId(id) || materialReturnRepository.existsByLotId(id)
                || costRepository.existsByLotId(id)) {
            throw BusinessRuleException.badRequest("검사·불량·소재 출고·소재 반품·생산 비용이 있는 LOT는 삭제할 수 없습니다.");
        }
        lotRepository.deleteById(id);
        lotRepository.flush();
        if (order != null) reevaluateOrderAfterLotDelete(order);
        return true;
    }

    // LOT 삭제 뒤 주문 상태를 LOT 현황에 맞게 다시 정한다(취소 주문은 그대로).
    private void reevaluateOrderAfterLotDelete(FactProductionOrder order) {
        if (ORDER_CANCELED.equals(order.getStatus())) return;
        String id = order.getProdOrderId();
        long lotTotal = lotRepository.sumLotQtyByProdOrderId(id);
        String next;
        if (lotTotal == 0) {
            next = ORDER_INSTRUCTED;
        } else if (lotRepository.countByProdOrderIdAndEndDateIsNull(id) == 0 && lotTotal >= order.getOrderQty()) {
            next = ORDER_COMPLETED;
        } else {
            next = ORDER_IN_PROGRESS;
        }
        if (next.equals(order.getStatus())) return;
        order.setStatus(next);
        orderRepository.save(order);
        log.info("[Production] LOT 삭제로 생산 주문 상태 재판정 prodOrderId={} 상태={}", id, next);
    }

    public Page<FactProductionDefectResponse> listDefects(Pageable pageable) {
        return defectRepository.findAll(pageable).map(FactProductionDefectResponse::from);
    }
    public Optional<FactProductionDefectResponse> getDefect(Long id) {
        return defectRepository.findById(id).map(FactProductionDefectResponse::from);
    }
    @Transactional
    public FactProductionDefectResponse createDefect(FactProductionDefectRequest request) {
        validator.check(lotRepository, request.getLotId(), "생산 로트");
        // 같은 LOT 의 동시 등록이 누적 검사를 같이 통과하지 못하게 LOT 행을 먼저 잠근 뒤 합계를 검사한다.
        FactProductionLot lot = lotRepository.findByIdForUpdate(request.getLotId())
                .orElseThrow(() -> BusinessRuleException.badRequest("선택한 생산 로트를 찾을 수 없습니다."));
        long recorded = defectRepository.sumDefectQtyByLot(lot.getLotId());
        if (recorded + request.getDefectQty() > lot.getLotQty()) {
            log.warn("[Production] 불량 수량 초과 lotId={} lotQty={} 기록={} 요청={}",
                    lot.getLotId(), lot.getLotQty(), recorded, request.getDefectQty());
            throw BusinessRuleException.badRequest("불량 수량이 LOT 수량을 넘을 수 없습니다. (LOT 수량 "
                    + lot.getLotQty() + "개, 기록된 불량 " + recorded + "개)");
        }
        // 가장 최근 검사의 합격 수량과 겹칠 수 없다: 누적 불량 <= LOT 수량 - 최근 검사 합격 수량
        FactQualityInspection latest = inspectionRepository.findFirstByLotIdOrderByInspectionIdDesc(lot.getLotId()).orElse(null);
        if (latest != null && recorded + request.getDefectQty() > lot.getLotQty() - latest.getPassedQty()) {
            log.warn("[Production] 불량 수량이 합격 수량과 충돌 lotId={} lotQty={} 합격={} 기록={} 요청={}",
                    lot.getLotId(), lot.getLotQty(), latest.getPassedQty(), recorded, request.getDefectQty());
            throw BusinessRuleException.badRequest("불량 수량이 최근 품질 검사의 합격 수량과 겹칠 수 없습니다. (LOT 수량 "
                    + lot.getLotQty() + "개, 최근 검사 합격 " + latest.getPassedQty() + "개, 기록된 불량 " + recorded + "개)");
        }
        if (latest != null && recorded + request.getDefectQty() + latest.getPassedQty() > latest.getInspectedQty()) {
            throw BusinessRuleException.badRequest("불량 수량과 합격 수량의 합이 최근 품질 검사의 검사 수량을 넘을 수 없습니다. (검사 수량 "
                    + latest.getInspectedQty() + "개, 합격 " + latest.getPassedQty() + "개, 기록된 불량 " + recorded + "개)");
        }
        FactProductionDefect entity = request.toEntity();
        log.info("[Production] 불량 등록 lotId={} qty={}", lot.getLotId(), request.getDefectQty());
        return FactProductionDefectResponse.from(defectRepository.save(entity));
    }
    @Transactional
    public boolean deleteDefect(Long id) {
        return MasterCrudSupport.delete(defectRepository, id);
    }

    public Page<FactProductionCostResponse> listCosts(Pageable pageable) {
        return costRepository.findAll(pageable).map(FactProductionCostResponse::from);
    }
    public Optional<FactProductionCostResponse> getCost(Long id) {
        return costRepository.findById(id).map(FactProductionCostResponse::from);
    }
    @Transactional
    public FactProductionCostResponse createCost(FactProductionCostRequest request) {
        validator.check(lotRepository, request.getLotId(), "생산 로트");
        FactProductionCost entity = request.toEntity();
        // 합계 = 소재비 + 인건비 + 제조간접비. 요청의 합계 값은 받지 않고 서버가 계산한다.
        entity.setMaterialCost(CostAmounts.nonNegative(entity.getMaterialCost(), "소재비"));
        entity.setLaborCost(CostAmounts.nonNegative(entity.getLaborCost(), "인건비"));
        entity.setOverheadCost(CostAmounts.nonNegative(entity.getOverheadCost(), "제조간접비"));
        entity.setTotalCost(entity.getMaterialCost().add(entity.getLaborCost()).add(entity.getOverheadCost()));
        return FactProductionCostResponse.from(costRepository.save(entity));
    }
    @Transactional
    public boolean deleteCost(Long id) {
        return MasterCrudSupport.delete(costRepository, id);
    }

    public Page<FactMaterialIssueResponse> listMaterialIssues(Pageable pageable) {
        return ResponseNames.fillPage(materialIssueRepository.findAll(pageable).map(FactMaterialIssueResponse::from));
    }
    public Optional<FactMaterialIssueResponse> getMaterialIssue(Long id) {
        return ResponseNames.fillOptional(materialIssueRepository.findById(id).map(FactMaterialIssueResponse::from));
    }
    @Transactional
    public FactMaterialIssueResponse createMaterialIssue(FactMaterialIssueRequest request) {
        validator.check(lotRepository, request.getLotId(), "생산 로트");
        refs.material(request.getMaterialId());
        refs.warehouse(request.getWarehouseId());
        FactMaterialIssue entity = request.toEntity();
        return ResponseNames.fillOne(FactMaterialIssueResponse.from(materialIssueRepository.save(entity)));
    }
    @Transactional
    public boolean deleteMaterialIssue(Long id) {
        FactMaterialIssue issue = materialIssueRepository.findById(id).orElse(null);
        if (issue == null) return false;
        // 반품 등록과 같은 LOT 행 잠금으로 직렬화한 뒤, 이 출고를 빼도 이미 반품된 수량을 덮는지 검사한다.
        lotRepository.findByIdForUpdate(issue.getLotId());
        BigDecimal issued = materialIssueRepository.sumIssuedQty(issue.getLotId(), issue.getMaterialId());
        BigDecimal returned = materialReturnRepository.sumReturnedQty(issue.getLotId(), issue.getMaterialId());
        if (issued.subtract(issue.getIssuedQty()).compareTo(returned) < 0) {
            log.warn("[Production] 소재 출고 삭제 거절 issueId={} lotId={} materialId={} 출고={} 반품={}",
                    id, issue.getLotId(), issue.getMaterialId(), issued, returned);
            throw BusinessRuleException.badRequest("이미 반품된 수량(" + qtyText(returned)
                    + "개)보다 출고가 적어지므로 삭제할 수 없습니다. 반품 기록을 먼저 삭제하세요.");
        }
        materialIssueRepository.deleteById(id);
        log.info("[Production] 소재 출고 삭제 issueId={} lotId={} materialId={}", id, issue.getLotId(), issue.getMaterialId());
        return true;
    }

    private static String qtyText(BigDecimal qty) {
        return qty.stripTrailingZeros().toPlainString();
    }


    public Page<FactMaterialReturnResponse> listMaterialReturns(Pageable pageable) {
        return ResponseNames.fillPage(materialReturnRepository.findAll(pageable).map(FactMaterialReturnResponse::from));
    }
    public Optional<FactMaterialReturnResponse> getMaterialReturn(Long id) {
        return ResponseNames.fillOptional(materialReturnRepository.findById(id).map(FactMaterialReturnResponse::from));
    }
    @Transactional
    public FactMaterialReturnResponse createMaterialReturn(FactMaterialReturnRequest request) {
        validator.check(lotRepository, request.getLotId(), "생산 로트");
        refs.material(request.getMaterialId());
        refs.warehouse(request.getWarehouseId());
        // 같은 LOT 의 출고 삭제·다른 반품 등록과 직렬화하도록 LOT 행을 먼저 잠근 뒤 누적 합계를 검사한다.
        lotRepository.findByIdForUpdate(request.getLotId())
                .orElseThrow(() -> BusinessRuleException.badRequest("선택한 생산 로트를 찾을 수 없습니다."));
        if (!materialIssueRepository.existsByLotIdAndMaterialId(request.getLotId(), request.getMaterialId())) {
            throw BusinessRuleException.badRequest("해당 LOT에 이 소재의 출고 기록이 없습니다.");
        }
        BigDecimal issued = materialIssueRepository.sumIssuedQty(request.getLotId(), request.getMaterialId());
        BigDecimal returned = materialReturnRepository.sumReturnedQty(request.getLotId(), request.getMaterialId());
        if (returned.add(request.getReturnedQty()).compareTo(issued) > 0) {
            log.warn("[Production] 소재 반품 수량 초과 lotId={} materialId={} 출고={} 기반품={} 요청={}",
                    request.getLotId(), request.getMaterialId(), issued, returned, request.getReturnedQty());
            throw BusinessRuleException.badRequest("반품 수량이 출고 수량을 넘을 수 없습니다. (출고 " + qtyText(issued)
                    + "개, 기반품 " + qtyText(returned) + "개)");
        }
        FactMaterialReturn entity = request.toEntity();
        log.info("[Production] 소재 반품 등록 lotId={} materialId={} qty={}",
                request.getLotId(), request.getMaterialId(), request.getReturnedQty());
        return ResponseNames.fillOne(FactMaterialReturnResponse.from(materialReturnRepository.save(entity)));
    }
    @Transactional
    public boolean deleteMaterialReturn(Long id) {
        return MasterCrudSupport.delete(materialReturnRepository, id);
    }

}
