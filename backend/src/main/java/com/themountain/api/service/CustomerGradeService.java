package com.themountain.api.service;

import com.themountain.api.entity.HistCustomerGrade;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import com.themountain.api.repository.HistCustomerGradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 고객 등급 재산정 및 등급 변경 이력 기록을 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerGradeService {

    private final DimCustomerRepository customerRepository;
    private final FactSalesOrderRepository orderRepository;
    private final HistCustomerGradeRepository customerGradeHistRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void recalculateCustomerGradeInTransaction(String customerId) {
        customerRepository.findById(customerId).ifPresent(customer -> {

            BigDecimal total =
                    orderRepository.netSpentByCustomerId(customerId);

            String newGrade;

            if (total.compareTo(new BigDecimal("3000000")) >= 0) {
                newGrade = "VIP";
            } else if (total.compareTo(new BigDecimal("1000000")) >= 0) {
                newGrade = "GOLD";
            } else if (total.compareTo(new BigDecimal("300000")) >= 0) {
                newGrade = "SILVER";
            } else {
                newGrade = "BRONZE";
            }

            String currentGrade = customer.getGrade();

            if (!newGrade.equals(currentGrade)) {

                customer.setGrade(newGrade);
                customer.setUpdatedAt(LocalDateTime.now());

                customerRepository.save(customer);

                HistCustomerGrade hist = new HistCustomerGrade();

                hist.setCustomerId(customerId);
                hist.setFromGrade(currentGrade);
                hist.setToGrade(newGrade);
                hist.setChangedDate(LocalDate.now());
                hist.setCreatedAt(LocalDateTime.now());
                hist.setUpdatedAt(LocalDateTime.now());

                customerGradeHistRepository.save(hist);
            }
        });
    }
}
