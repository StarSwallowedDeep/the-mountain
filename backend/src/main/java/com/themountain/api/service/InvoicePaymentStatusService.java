package com.themountain.api.service;

import com.themountain.api.entity.FactAccountsPayable;
import com.themountain.api.entity.FactPurchaseInvoice;
import com.themountain.api.repository.FactAccountsPayableRepository;
import com.themountain.api.repository.FactPurchaseInvoiceRepository;
import com.themountain.api.repository.FactSupplierPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 구매 인보이스의 지급 상태(미지급/지급완료)를 공급업체 결제 합계로 정한다.
 * 인보이스의 paymentStatus 와 같은 인보이스의 매입채무 status 를 항상 같은 값으로 맞춘다.
 * 호출하는 쪽이 인보이스 행을 {@link #lock}으로 잠근 트랜잭션 안에서 부른다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvoicePaymentStatusService {
    public static final String UNPAID = "미지급";
    public static final String PAID = "지급완료";

    private final FactPurchaseInvoiceRepository invoiceRepository;
    private final FactSupplierPaymentRepository paymentRepository;
    private final FactAccountsPayableRepository payableRepository;

    /** 인보이스 행을 FOR UPDATE 로 잠근다(상태 계산 전에 호출). */
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<FactPurchaseInvoice> lock(String invoiceId) {
        return invoiceRepository.findByIdForUpdate(invoiceId);
    }

    /** 지급 합계가 인보이스 금액 이상이면 지급완료, 아니면 미지급. */
    public String statusFor(FactPurchaseInvoice invoice) {
        BigDecimal paid = paymentRepository.sumAmountByInvoiceId(invoice.getInvoiceId());
        return paid.compareTo(invoice.getAmount()) >= 0 ? PAID : UNPAID;
    }

    /** 인보이스와 그 매입채무의 상태를 지급 합계에 맞춘다. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void sync(FactPurchaseInvoice invoice) {
        String status = statusFor(invoice);
        if (!status.equals(invoice.getPaymentStatus())) {
            invoice.setPaymentStatus(status);
            invoiceRepository.save(invoice);
        }
        for (FactAccountsPayable payable : payableRepository.findByInvoiceId(invoice.getInvoiceId())) {
            if (!status.equals(payable.getStatus())) {
                payable.setStatus(status);
                payableRepository.save(payable);
            }
        }
        log.info("[Procurement] 인보이스 지급 상태 갱신 invoiceId={} status={}", invoice.getInvoiceId(), status);
    }
}
