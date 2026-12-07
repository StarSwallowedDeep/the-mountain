package com.themountain.api.repository;

import com.themountain.api.entity.MartSalesRepPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MartSalesRepPerformanceRepository extends JpaRepository<MartSalesRepPerformance, Long> {

    // 채널 단위로 지우고 다시 만들기 위해 월 전체 삭제 대신 채널별 삭제를 쓴다
    @Modifying
    @Query("DELETE FROM MartSalesRepPerformance m WHERE m.yearMonth = :yearMonth AND m.assignedChannelId = :channelId")
    void deleteByYearMonthAndAssignedChannelId(@Param("yearMonth") String yearMonth, @Param("channelId") String channelId);
}
