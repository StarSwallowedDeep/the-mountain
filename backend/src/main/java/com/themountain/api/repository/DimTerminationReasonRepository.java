package com.themountain.api.repository;

import com.themountain.api.entity.DimTerminationReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimTerminationReasonRepository extends JpaRepository<DimTerminationReason, String> {
}
