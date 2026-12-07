package com.themountain.api.repository;

import com.themountain.api.entity.DimAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimAccountRepository extends JpaRepository<DimAccount, String> {
}
