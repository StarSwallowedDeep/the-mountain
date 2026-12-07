package com.themountain.api.repository;

import com.themountain.api.entity.FactApprovalAttachment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactApprovalAttachmentRepository extends JpaRepository<FactApprovalAttachment, Long> {

    List<FactApprovalAttachment> findByApprovalIdOrderByAttachIdAsc(Long approvalId);

    long countByApprovalId(Long approvalId);
}
