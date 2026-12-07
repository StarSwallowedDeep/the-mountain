package com.themountain.api.repository;

import com.themountain.api.entity.SnapHeadcount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface SnapHeadcountRepository extends JpaRepository<SnapHeadcount, Long> {

    // 같은 기준일을 다시 만들 때 기존 행을 지운다
    void deleteBySnapshotDate(LocalDate snapshotDate);
}
