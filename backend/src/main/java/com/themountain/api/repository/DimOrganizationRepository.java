package com.themountain.api.repository;

import com.themountain.api.entity.DimOrganization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DimOrganizationRepository extends JpaRepository<DimOrganization, Long> {

    boolean existsByParentOrgId(Long parentOrgId);

    Optional<DimOrganization> findFirstByOrgName(String orgName);
}
