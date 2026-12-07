package com.themountain.api.repository;

import com.themountain.api.entity.DimCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimCouponRepository extends JpaRepository<DimCoupon, Long> {
}
