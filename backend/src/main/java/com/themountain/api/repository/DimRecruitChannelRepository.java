package com.themountain.api.repository;

import com.themountain.api.entity.DimRecruitChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimRecruitChannelRepository extends JpaRepository<DimRecruitChannel, String> {
}
