package com.themountain.api.repository;

import com.themountain.api.entity.HistOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistOrderStatusRepository extends JpaRepository<HistOrderStatus, Long> {
}
