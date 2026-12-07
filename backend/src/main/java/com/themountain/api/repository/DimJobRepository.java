package com.themountain.api.repository;

import com.themountain.api.entity.DimJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DimJobRepository extends JpaRepository<DimJob, Long> {

    Optional<DimJob> findFirstByJobName(String jobName);
}
