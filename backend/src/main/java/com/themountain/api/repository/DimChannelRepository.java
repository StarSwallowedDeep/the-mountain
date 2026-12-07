package com.themountain.api.repository;

import com.themountain.api.entity.DimChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimChannelRepository extends JpaRepository<DimChannel, String> {
}
