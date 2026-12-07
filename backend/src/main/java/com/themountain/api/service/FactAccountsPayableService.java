package com.themountain.api.service;

import com.themountain.api.dto.finance.FactAccountsPayableRequest;
import com.themountain.api.dto.finance.FactAccountsPayableResponse;
import com.themountain.api.entity.FactAccountsPayable;
import com.themountain.api.entity.FactPurchaseInvoice;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactAccountsPayableRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ReferenceConsistency;
import com.themountain.api.service.support.ResponseNames;
import com.themountain.api.service.support.TransactionReferences;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.repository.FactSupplierPaymentRepository;

import java.math.BigDecimal;

/** FactAccountsPayable의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactAccountsPayableService extends AbstractJpaDtoCrudService<FactAccountsPayable, Long, FactAccountsPayableRequest, FactAccountsPayableResponse> {
    private final MasterReferences refs;
    private final TransactionReferences txRefs;
    private final ReferenceConsistency consistency;
    private final InvoicePaymentStatusService invoicePaymentStatus;
    private final FactSupplierPaymentRepository supplierPaymentRepository;
    private final FactAccountsPayableRepository payableRepository;

    public FactAccountsPayableService(FactAccountsPayableRepository repository, MasterReferences refs, TransactionReferences txRefs, ReferenceConsistency consistency,
                                      InvoicePaymentStatusService invoicePaymentStatus,
                                      FactSupplierPaymentRepository supplierPaymentRepository) {
        super(repository, FactAccountsPayableRequest::toEntity, FactAccountsPayableResponse::from);
        this.payableRepository = repository;
        this.refs = refs;
        this.txRefs = txRefs;
        this.consistency = consistency;
        this.invoicePaymentStatus = invoicePaymentStatus;
        this.supplierPaymentRepository = supplierPaymentRepository;
    }

    @Override
    protected void validate(FactAccountsPayableRequest request) {
        refs.supplier(request.getSupplierId());
        txRefs.purchaseInvoice(request.getInvoiceId());
        consistency.invoiceSupplier(request.getInvoiceId(), request.getSupplierId());
    }

    // 지급이 끝났거나 지급 내역이 있는 매입채무는 삭제할 수 없다(지급 기록과 어긋나지 않게).
    @Override
    @Transactional
    public void deleteById(Long id) {
        FactAccountsPayable payable = findById(id).orElse(null);
        if (payable != null && (InvoicePaymentStatusService.PAID.equals(payable.getStatus())
                || supplierPaymentRepository.existsByInvoiceId(payable.getInvoiceId()))) {
            throw BusinessRuleException.badRequest("지급 내역이 있거나 지급완료된 매입채무는 삭제할 수 없습니다.");
        }
        super.deleteById(id);
    }

    // 상태는 서버가 정한다: 인보이스를 잠근 뒤 지급 합계로 계산한다(보통 미지급, 이미 전액 지급된 인보이스면 지급완료).
    @Override
    @Transactional
    public FactAccountsPayableResponse create(FactAccountsPayableRequest request) {
        validate(request);
        FactPurchaseInvoice invoice = invoicePaymentStatus.lock(request.getInvoiceId())
                .orElseThrow(() -> BusinessRuleException.notFound("구매 인보이스를 찾을 수 없습니다."));
        if (request.getDueDate() != null && invoice.getInvoiceDate() != null
                && request.getDueDate().isBefore(invoice.getInvoiceDate())) {
            throw BusinessRuleException.badRequest("만기일은 인보이스 일자(" + invoice.getInvoiceDate() + ")보다 빠를 수 없습니다.");
        }
        BigDecimal registered = payableRepository.sumAmountByInvoiceId(request.getInvoiceId());
        if (registered.add(request.getAmount()).compareTo(invoice.getAmount()) > 0) {
            throw BusinessRuleException.badRequest("같은 인보이스의 매입채무 합계는 인보이스 금액을 넘을 수 없습니다. (인보이스 금액 "
                    + invoice.getAmount().stripTrailingZeros().toPlainString() + "원, 이미 등록 "
                    + registered.stripTrailingZeros().toPlainString() + "원)");
        }
        FactAccountsPayable entity = request.toEntity();
        entity.setStatus(invoicePaymentStatus.statusFor(invoice));
        return ResponseNames.fillOne(FactAccountsPayableResponse.from(save(entity)));
    }
}
