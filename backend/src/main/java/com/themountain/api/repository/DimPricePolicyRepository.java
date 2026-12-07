package com.themountain.api.repository;

import com.themountain.api.entity.DimPricePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DimPricePolicyRepository extends JpaRepository<DimPricePolicy, Long> {

    /** 초기 데이터(기본 정책 "정상가") 조회용 */
    Optional<DimPricePolicy> findFirstByPolicyName(String policyName);
}
