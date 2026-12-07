package com.themountain.api.repository;

import com.themountain.api.entity.FactCsInquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactCsInquiryRepository extends JpaRepository<FactCsInquiry, Long> {

    List<FactCsInquiry> findByCustomerIdOrderByCreatedDateDesc(String customerId);

    long countByStatus(String status);
}
