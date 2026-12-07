package com.themountain.api.service.support;

import com.themountain.api.repository.DimRecruitChannelRepository;
import com.themountain.api.repository.FactProductionLotRepository;
import com.themountain.api.repository.FactProductionOrderRepository;
import com.themountain.api.repository.FactPurchaseInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 생산·구매 등 거래 기록과 일부 마스터의 존재 검증.
 * 값이 비어 있으면 검사하지 않는다.
 */
@Component
@RequiredArgsConstructor
public class TransactionReferences {
    private final ReferenceValidator validator;
    private final FactProductionOrderRepository productionOrderRepository;
    private final FactProductionLotRepository productionLotRepository;
    private final FactPurchaseInvoiceRepository purchaseInvoiceRepository;
    private final DimRecruitChannelRepository recruitChannelRepository;

    public void productionOrder(String id) { validator.check(productionOrderRepository, id, "생산 지시"); }
    public void productionLot(String id) { validator.check(productionLotRepository, id, "생산 로트"); }
    public void purchaseInvoice(String id) { validator.check(purchaseInvoiceRepository, id, "구매 인보이스"); }
    public void claimReason(String id) { ClaimReasonCodes.check(id); }
    public void recruitChannel(String id) { validator.check(recruitChannelRepository, id, "채용 채널"); }
}
