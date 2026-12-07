package com.themountain.api.repository;

import com.themountain.api.entity.FactJournalEntry;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactJournalEntryRepository extends JpaRepository<FactJournalEntry, Long> {
    long countByJournalId(String journalId);

    /** 전표를 지울 때 소속 분개를 함께 지운다. */
    void deleteByJournalId(String journalId);

    /** 분개가 없으면 null. */
    @Query("select sum(e.debitAmount) from FactJournalEntry e where e.journalId = :journalId")
    BigDecimal sumDebitByJournalId(@Param("journalId") String journalId);

    @Query("select sum(e.creditAmount) from FactJournalEntry e where e.journalId = :journalId")
    BigDecimal sumCreditByJournalId(@Param("journalId") String journalId);

    /**
     * 손익계산서용: 기간 안의 확정 전표 분개를 (조직, 계정)별로 합산한다.
     * 조직은 전표의 비용센터에서 유도하며 비용센터가 없으면 null. 계정이 dim_account 에 없으면 유형·분류가 null.
     * 행: [orgId, accountId, accountType, accountCategory, 분개 건수, 차변 합, 대변 합]
     */
    @Query("select c.orgId, e.accountId, a.accountType, a.accountCategory, count(e), sum(e.debitAmount), sum(e.creditAmount) "
            + "from FactJournalEntry e "
            + "join FactJournal j on j.journalId = e.journalId "
            + "left join DimAccount a on a.accountId = e.accountId "
            + "left join DimCostCenter c on c.costCenterId = j.costCenterId "
            + "where j.status = :status and j.journalDate between :start and :end "
            + "group by c.orgId, e.accountId, a.accountType, a.accountCategory")
    List<Object[]> aggregateConfirmedByOrgAndAccount(@Param("status") String status,
                                                     @Param("start") LocalDate start,
                                                     @Param("end") LocalDate end);
}