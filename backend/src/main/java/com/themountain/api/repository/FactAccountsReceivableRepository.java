package com.themountain.api.repository;

import com.themountain.api.entity.FactAccountsReceivable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FactAccountsReceivableRepository extends JpaRepository<FactAccountsReceivable, Long> {
    /** 회수 금액을 더하기 전에 매출채권 행을 FOR UPDATE 로 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from FactAccountsReceivable a where a.arId = :arId")
    Optional<FactAccountsReceivable> findByIdForUpdate(@Param("arId") Long arId);
}
