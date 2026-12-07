package com.themountain.api.repository;

import com.themountain.api.entity.FactJournal;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactJournalRepository extends JpaRepository<FactJournal, String> {
    /** 상태를 검사하기 전에 전표 행을 FOR UPDATE 로 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select j from FactJournal j where j.journalId = :journalId")
    Optional<FactJournal> findByIdForUpdate(@Param("journalId") String journalId);
}