package com.themountain.api.repository;

import com.themountain.api.entity.FactTransfer;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactTransferRepository extends JpaRepository<FactTransfer, Long> {
    /** 취소 상태를 검사하기 전에 이동 행을 FOR UPDATE 로 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from FactTransfer t where t.transferId = :transferId")
    Optional<FactTransfer> findByIdForUpdate(@Param("transferId") Long transferId);
}
