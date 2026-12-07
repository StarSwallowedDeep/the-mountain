package com.themountain.api.repository;

import com.themountain.api.entity.FactPurchaseInvoice;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FactPurchaseInvoiceRepository extends JpaRepository<FactPurchaseInvoice, String> {
    boolean existsByPoId(String poId);

    /** 같은 발주에 이미 등록된 인보이스 금액 합계(없으면 0). */
    @Query("select coalesce(sum(i.amount), 0) from FactPurchaseInvoice i where i.poId = :poId")
    java.math.BigDecimal sumAmountByPoId(@Param("poId") String poId);

    /** 지급 합계를 계산하기 전에 인보이스 행을 FOR UPDATE 로 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from FactPurchaseInvoice i where i.invoiceId = :invoiceId")
    Optional<FactPurchaseInvoice> findByIdForUpdate(@Param("invoiceId") String invoiceId);
}
