package com.themountain.api.repository;

import com.themountain.api.entity.HistCustomerGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistCustomerGradeRepository extends JpaRepository<HistCustomerGrade, Long> {
}
