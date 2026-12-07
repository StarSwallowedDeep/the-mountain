package com.themountain.api.repository;

import com.themountain.api.entity.FactApprovalLine;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactApprovalLineRepository extends JpaRepository<FactApprovalLine, Long> {

    List<FactApprovalLine> findByApprovalIdOrderByStepNoAsc(Long approvalId);

    List<FactApprovalLine> findByApprovalIdInOrderByApprovalIdAscStepNoAsc(Collection<Long> approvalIds);

    boolean existsByApprovalIdAndApproverId(Long approvalId, String approverId);

    /** 결재선 교체·문서 삭제용. 즉시 실행되어 같은 트랜잭션의 이후 INSERT 와 (approval_id, step_no) 가 충돌하지 않는다. */
    @Modifying(flushAutomatically = true)
    @Query("delete from FactApprovalLine l where l.approvalId = :approvalId")
    int deleteAllByApprovalId(@Param("approvalId") Long approvalId);
}
