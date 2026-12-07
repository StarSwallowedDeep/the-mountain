package com.themountain.api.repository;

import com.themountain.api.entity.FactAccountsPayable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FactAccountsPayableRepository extends JpaRepository<FactAccountsPayable, Long> {
    /** 같은 인보이스의 매입채무. 지급 합계가 바뀌면 상태를 함께 바꾼다. */
    List<FactAccountsPayable> findByInvoiceId(String invoiceId);

    boolean existsByInvoiceId(String invoiceId);

    /** 같은 인보이스에 이미 등록된 매입채무 금액 합계. */
    @Query("select coalesce(sum(p.amount), 0) from FactAccountsPayable p where p.invoiceId = :invoiceId")
    BigDecimal sumAmountByInvoiceId(@Param("invoiceId") String invoiceId);
}
