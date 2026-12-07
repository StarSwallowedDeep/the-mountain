package com.themountain.api.repository;

import com.themountain.api.entity.SnapInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface SnapInventoryRepository extends JpaRepository<SnapInventory, Long> {

    // 같은 기준일을 다시 만들 때 기존 행을 지운다
    void deleteBySnapshotDate(LocalDate snapshotDate);
}
