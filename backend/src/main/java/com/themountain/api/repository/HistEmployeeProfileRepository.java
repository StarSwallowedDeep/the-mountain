package com.themountain.api.repository;

import com.themountain.api.entity.HistEmployeeProfile;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistEmployeeProfileRepository
        extends JpaRepository<HistEmployeeProfile, Long> {

    // 특정 직원의 정보 변경 이력을 최신순으로 조회
    List<HistEmployeeProfile> findByEmployeeIdOrderByHistoryIdDesc(
            String employeeId
    );
}
