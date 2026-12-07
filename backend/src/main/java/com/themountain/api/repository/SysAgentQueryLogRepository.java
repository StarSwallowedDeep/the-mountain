package com.themountain.api.repository;

import com.themountain.api.entity.SysAgentQueryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SysAgentQueryLogRepository extends JpaRepository<SysAgentQueryLog, Long> {
}
