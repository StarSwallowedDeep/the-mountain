package com.themountain.api.repository;

import com.themountain.api.entity.DimLeavePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DimLeavePolicyRepository extends JpaRepository<DimLeavePolicy, Long> {

    List<DimLeavePolicy> findAllByOrderByMinYearsAsc();
}