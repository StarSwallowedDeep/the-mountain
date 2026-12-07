package com.themountain.api.repository;

import com.themountain.api.entity.FactSupplierPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface FactSupplierPaymentRepository extends JpaRepository<FactSupplierPayment, Long> {
    boolean existsByInvoiceId(String invoiceId);

    /** 인보이스의 지급 금액 합계. 지급이 없으면 0. */
    @Query("select coalesce(sum(p.amount), 0) from FactSupplierPayment p where p.invoiceId = :invoiceId")
    BigDecimal sumAmountByInvoiceId(@Param("invoiceId") String invoiceId);
}
