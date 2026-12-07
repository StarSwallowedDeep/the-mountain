package com.themountain.api.repository;

import com.themountain.api.entity.FactApproval;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface FactApprovalRepository extends JpaRepository<FactApproval, Long> {

    /** 상태를 검사하기 전에 문서 행을 FOR UPDATE 로 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from FactApproval a where a.approvalId = :id")
    Optional<FactApproval> findByIdForUpdate(@Param("id") Long id);

    /**
     * 목록 검색 조건. q 가 빈 문자열이면 검색어를 쓰지 않고, status 가 빈 문자열이면 상태를 거르지 않는다.
     * 기간은 등록일(createdAt) 기준이며 fromAt 이상 toAt 미만이다(호출부가 기본값을 채워 보낸다).
     */
    String SEARCH = " and (:q = '' or lower(a.title) like concat('%', :q, '%')"
            + " or lower(a.docNo) like concat('%', :q, '%')"
            + " or lower(a.requesterId) like concat('%', :q, '%'))"
            + " and (:status = '' or a.status = :status)"
            + " and a.createdAt >= :fromAt and a.createdAt < :toAt";

    // 전체 문서
    @Query(value = "select a from FactApproval a where 1 = 1" + SEARCH,
            countQuery = "select count(a) from FactApproval a where 1 = 1" + SEARCH)
    Page<FactApproval> searchAll(@Param("q") String q, @Param("status") String status,
            @Param("fromAt") LocalDateTime fromAt, @Param("toAt") LocalDateTime toAt,
            Pageable pageable);

    // 기안자 본인의 문서
    @Query(value = "select a from FactApproval a where a.requesterId = :requesterId" + SEARCH,
            countQuery = "select count(a) from FactApproval a where a.requesterId = :requesterId" + SEARCH)
    Page<FactApproval> searchByRequester(@Param("requesterId") String requesterId,
            @Param("q") String q, @Param("status") String status,
            @Param("fromAt") LocalDateTime fromAt, @Param("toAt") LocalDateTime toAt,
            Pageable pageable);

    // 지금 내가 결재할 차례인 문서 (상신 상태이며, 대기 중인 가장 앞 단계의 결재자가 본인)
    String INBOX = " a.status = '상신' and exists ("
            + "select l.lineId from FactApprovalLine l where l.approvalId = a.approvalId "
            + "and l.approverId = :employeeId and l.status = '대기' "
            + "and l.stepNo = (select min(l2.stepNo) from FactApprovalLine l2 "
            + "where l2.approvalId = a.approvalId and l2.status = '대기'))";

    @Query(value = "select a from FactApproval a where" + INBOX + SEARCH,
            countQuery = "select count(a) from FactApproval a where" + INBOX + SEARCH)
    Page<FactApproval> findInbox(@Param("employeeId") String employeeId,
            @Param("q") String q, @Param("status") String status,
            @Param("fromAt") LocalDateTime fromAt, @Param("toAt") LocalDateTime toAt,
            Pageable pageable);
}
