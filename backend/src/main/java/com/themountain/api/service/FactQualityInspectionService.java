package com.themountain.api.service;

import com.themountain.api.dto.production.FactQualityInspectionRequest;
import com.themountain.api.dto.production.FactQualityInspectionResponse;
import com.themountain.api.entity.FactProductionLot;
import com.themountain.api.entity.FactQualityInspection;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactProductionDefectRepository;
import com.themountain.api.repository.FactProductionLotRepository;
import com.themountain.api.repository.FactQualityInspectionRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.TransactionReferences;
import org.springframework.stereotype.Service;

/** FactQualityInspection의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactQualityInspectionService extends AbstractJpaDtoCrudService<FactQualityInspection, Long, FactQualityInspectionRequest, FactQualityInspectionResponse> {
    private final MasterReferences refs;
    private final TransactionReferences txRefs;
    private final FactProductionLotRepository lotRepository;
    private final FactProductionDefectRepository defectRepository;

    public FactQualityInspectionService(FactQualityInspectionRepository repository, MasterReferences refs,
                                        TransactionReferences txRefs, FactProductionLotRepository lotRepository,
                                        FactProductionDefectRepository defectRepository) {
        super(repository, FactQualityInspectionRequest::toEntity, FactQualityInspectionResponse::from);
        this.refs = refs;
        this.txRefs = txRefs;
        this.lotRepository = lotRepository;
        this.defectRepository = defectRepository;
    }

    @Override
    protected void validate(FactQualityInspectionRequest request) {
        txRefs.productionLot(request.getLotId());
        refs.employee(request.getInspectorEmployeeId());
        // 재검사를 허용하므로 누적 제한은 없다. 한 번의 검사 기준으로만 비교한다(LOT 수량은 등록 후 바뀌지 않는다).
        int inspected = request.getInspectedQty();
        int passed = request.getPassedQty();
        if (inspected < 0 || passed < 0) {
            throw BusinessRuleException.badRequest("검사 수량과 합격 수량은 0 이상이어야 합니다.");
        }
        // 불량 등록과 직렬화하도록 LOT 행을 먼저 잠근 뒤 누적 불량을 검사한다.
        FactProductionLot lot = lotRepository.findByIdForUpdate(request.getLotId())
                .orElseThrow(() -> BusinessRuleException.badRequest("선택한 생산 로트를 찾을 수 없습니다."));
        if (inspected > lot.getLotQty()) {
            throw BusinessRuleException.badRequest("검사 수량이 LOT 수량을 넘을 수 없습니다. (LOT 수량 " + lot.getLotQty() + "개)");
        }
        if (passed > inspected) {
            throw BusinessRuleException.badRequest("합격 수량이 검사 수량을 넘을 수 없습니다. (검사 수량 " + inspected + "개)");
        }
        // 불량으로 기록된 수량은 합격일 수 없다: 합격 수량 <= LOT 수량 - 누적 불량
        long defects = defectRepository.sumDefectQtyByLot(lot.getLotId());
        if (passed > lot.getLotQty() - defects) {
            throw BusinessRuleException.badRequest("합격 수량이 LOT 수량에서 이미 등록된 불량 수량을 뺀 값을 넘을 수 없습니다. (LOT 수량 "
                    + lot.getLotQty() + "개, 등록된 불량 " + defects + "개)");
        }
    }
}
