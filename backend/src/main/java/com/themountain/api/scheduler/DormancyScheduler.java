package com.themountain.api.scheduler;

import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.SysLoginAccountRepository;
import com.themountain.api.service.DormancyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 휴면 전환 배치. 매일 03:30에 마지막 로그인 후 설정 일수가 지난 계정을 휴면으로 바꾼다.
 * 일수는 dormancy.customer-days / dormancy.employee-days 설정을 따른다.
 * 계정마다 DormancyService 호출(별도 트랜잭션)로 처리해 한 건의 실패가 전체를 롤백시키지 않게 한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DormancyScheduler {

    private final DimCustomerRepository customerRepo;
    private final SysLoginAccountRepository loginAccountRepo;
    private final DormancyService dormancyService;

    @Value("${dormancy.customer-days:365}")
    private int customerDays;
    @Value("${dormancy.employee-days:90}")
    private int employeeDays;

    @Scheduled(cron = "0 30 3 * * *", zone = "Asia/Seoul")
    public void markDormantAccounts() {
        LocalDateTime now = LocalDateTime.now();
        markCustomers(now.minusDays(customerDays));
        markEmployees(now.minusDays(employeeDays));
    }

    private void markCustomers(LocalDateTime cutoff) {
        // 마지막 방문 기록이 없는 고객은 가입일 기준으로 판정한다.
        List<String> ids = customerRepo.findDormancyTargetIds(cutoff, cutoff.toLocalDate());
        int processed = 0;
        int failed = 0;
        for (String customerId : ids) {
            try {
                if (dormancyService.dormantCustomer(customerId)) processed++;
            } catch (RuntimeException e) {
                failed++;
                log.warn("[DormancyScheduler] 고객 휴면 전환 실패 - 고객 {}: {}", customerId, e.getMessage());
            }
        }
        log.info("[DormancyScheduler] 고객 휴면 전환 완료: 대상 {}명, 처리 {}명, 실패 {}명", ids.size(), processed, failed);
    }

    private void markEmployees(LocalDateTime cutoff) {
        List<String> ids = loginAccountRepo.findDormantEmployeeAccountIds(cutoff);
        int processed = 0;
        int failed = 0;
        for (String accountId : ids) {
            try {
                if (dormancyService.dormantEmployee(accountId)) processed++;
            } catch (RuntimeException e) {
                failed++;
                log.warn("[DormancyScheduler] 직원 휴면 전환 실패 - 계정 {}: {}", accountId, e.getMessage());
            }
        }
        log.info("[DormancyScheduler] 직원 휴면 전환 완료: 대상 {}건, 처리 {}건, 실패 {}건", ids.size(), processed, failed);
    }
}
