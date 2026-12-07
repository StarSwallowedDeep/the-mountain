package com.themountain.api.service;

import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.FactCsInquiryRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDashboardService {

    private final FactSalesOrderRepository orderRepository;
    private final DimCustomerRepository customerRepository;
    private final FactCsInquiryRepository inquiryRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> getKpis() {
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = monthStart.plusMonths(1);

        BigDecimal monthlyRevenue = orderRepository.netRevenueBetween(monthStart, monthEnd);
        long monthlyOrders = orderRepository.countOrdersBetween(monthStart, monthEnd);
        long activeCustomers = customerRepository.countActiveCustomers();
        long pendingInquiries = inquiryRepository.countByStatus("접수");

        return Map.of(
                "monthlyRevenue", monthlyRevenue,
                "monthlyOrders", monthlyOrders,
                "activeCustomers", activeCustomers,
                "pendingInquiries", pendingInquiries
        );
    }
}
