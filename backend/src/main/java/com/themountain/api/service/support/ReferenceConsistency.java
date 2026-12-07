package com.themountain.api.service.support;

import com.themountain.api.entity.DimStore;
import com.themountain.api.entity.FactPurchaseInvoice;
import com.themountain.api.entity.FactPurchaseOrder;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimStoreRepository;
import com.themountain.api.repository.FactPurchaseInvoiceRepository;
import com.themountain.api.repository.FactPurchaseOrderRepository;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 한 요청에 함께 들어온 두 값이 서로 맞는 짝인지 확인한다(예: 인보이스의 공급업체와 요청의 공급업체).
 * 각 ID가 존재하는지는 {@link MasterReferences}·{@link TransactionReferences}가 먼저 확인하므로,
 * 여기서는 두 값이 모두 있고 대상 행도 찾을 때만 비교하고 그렇지 않으면 건너뛴다.
 * 금액·장부에 직접 영향이 있는 짝만 둔다.
 */
@Component
@RequiredArgsConstructor
public class ReferenceConsistency {
    private final FactPurchaseInvoiceRepository purchaseInvoiceRepository;
    private final FactPurchaseOrderRepository purchaseOrderRepository;
    private final DimStoreRepository storeRepository;

    /** 인보이스의 공급업체가 요청의 공급업체와 같아야 한다(지급·매입채무). */
    public void invoiceSupplier(String invoiceId, Long supplierId) {
        if (invoiceId == null || supplierId == null) return;
        Optional<FactPurchaseInvoice> invoice = purchaseInvoiceRepository.findById(invoiceId);
        if (invoice.isPresent() && !Objects.equals(invoice.get().getSupplierId(), supplierId)) {
            throw mismatch("구매 인보이스", "공급업체");
        }
    }

    /** 발주의 공급업체가 요청의 공급업체와 같아야 한다(구매 인보이스). */
    public void purchaseOrderSupplier(String poId, Long supplierId) {
        if (poId == null || supplierId == null) return;
        Optional<FactPurchaseOrder> order = purchaseOrderRepository.findById(poId);
        if (order.isPresent() && !Objects.equals(order.get().getSupplierId(), supplierId)) {
            throw mismatch("구매 주문", "공급업체");
        }
    }

    /** 매장이 속한 채널이 요청의 채널과 같아야 한다(매출). */
    public void storeChannel(Long storeId, String channelId) {
        if (storeId == null || channelId == null) return;
        Optional<DimStore> store = storeRepository.findById(storeId);
        if (store.isPresent() && !Objects.equals(store.get().getChannelId(), channelId)) {
            throw mismatch("매장", "채널");
        }
    }

    private BusinessRuleException mismatch(String source, String field) {
        return BusinessRuleException.badRequest("선택한 " + source + "의 " + field + "와(과) 입력한 " + field + "이(가) 일치하지 않습니다.");
    }
}
