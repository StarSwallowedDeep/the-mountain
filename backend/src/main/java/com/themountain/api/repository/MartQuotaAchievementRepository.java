package com.themountain.api.repository;

import com.themountain.api.entity.MartQuotaAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MartQuotaAchievementRepository extends JpaRepository<MartQuotaAchievement, Long> {

    // 영업조직 단위로 지우고 다시 만들기 위해 월 전체 삭제 대신 조직별 삭제를 쓴다
    @Modifying
    @Query("DELETE FROM MartQuotaAchievement m WHERE m.yearMonth = :yearMonth AND m.salesOrgId = :salesOrgId")
    void deleteByYearMonthAndSalesOrgId(@Param("yearMonth") String yearMonth, @Param("salesOrgId") Long salesOrgId);
}
