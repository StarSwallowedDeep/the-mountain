package com.themountain.api.service;

import com.themountain.api.entity.DimCustomer;
import com.themountain.api.entity.HistDormancy;
import com.themountain.api.entity.SysLoginAccount;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.HistDormancyRepository;
import com.themountain.api.repository.SysLoginAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** 휴면 전환·해제 처리. 메서드 하나가 계정 1건의 트랜잭션이다(스케줄러가 건마다 호출). */
@Slf4j
@Service
@RequiredArgsConstructor
public class DormancyService {

    static final String STATUS_ACTIVE = "활성";
    static final String STATUS_DORMANT = "휴면";
    private static final String EVENT_DORMANT = "DORMANT";
    private static final String EVENT_ACTIVE = "ACTIVE";
    private static final String REASON_INACTIVITY = "INACTIVITY";
    private static final String REASON_SELF_REACTIVATE = "SELF_REACTIVATE";

    private final DimCustomerRepository customerRepo;
    private final SysLoginAccountRepository loginAccountRepo;
    private final HistDormancyRepository histDormancyRepo;

    /** 고객 1명을 휴면으로 전환한다. 계정이 활성이 아니면(탈퇴 등) 건드리지 않는다. */
    @Transactional
    public boolean dormantCustomer(String customerId) {
        DimCustomer customer = customerRepo.findById(customerId).orElse(null);
        SysLoginAccount account = loginAccountRepo.findByRefId(customerId).orElse(null);
        if (customer == null || account == null
                || !"고객".equals(account.getAccountType())
                || !STATUS_ACTIVE.equals(account.getStatus())) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        customer.setDormancyYn("Y");
        customer.setUpdatedAt(now);
        customerRepo.save(customer);
        account.setStatus(STATUS_DORMANT);
        account.setUpdatedAt(now);
        loginAccountRepo.save(account);
        recordHistory(customerId, EVENT_DORMANT, REASON_INACTIVITY, now);
        log.info("[Dormancy] 고객 휴면 전환 - 고객 {}", customerId);
        return true;
    }

    /** 휴면 고객이 로그인하며 스스로 활성화한다. 로그인 트랜잭션 안에서 호출된다. */
    @Transactional
    public void reactivateCustomer(SysLoginAccount account) {
        LocalDateTime now = LocalDateTime.now();
        account.setStatus(STATUS_ACTIVE);
        account.setUpdatedAt(now);
        loginAccountRepo.save(account);
        DimCustomer customer = customerRepo.findById(account.getRefId()).orElse(null);
        if (customer != null) {
            customer.setDormancyYn("N");
            customer.setLastVisitDt(now);
            customer.setUpdatedAt(now);
            customerRepo.save(customer);
        }
        recordHistory(account.getRefId(), EVENT_ACTIVE, REASON_SELF_REACTIVATE, now);
        log.info("[Dormancy] 고객 휴면 해제 - 고객 {}", account.getRefId());
    }

    /** 직원 계정 1건을 휴면으로 전환한다(직원 이력 테이블이 없어 로그에 계정 ID만 남긴다). */
    @Transactional
    public boolean dormantEmployee(String accountId) {
        SysLoginAccount account = loginAccountRepo.findById(accountId).orElse(null);
        if (account == null || !"직원".equals(account.getAccountType()) || !STATUS_ACTIVE.equals(account.getStatus())) {
            return false;
        }
        account.setStatus(STATUS_DORMANT);
        account.setUpdatedAt(LocalDateTime.now());
        loginAccountRepo.save(account);
        log.info("[Dormancy] 직원 계정 휴면 전환 - 계정 {}", accountId);
        return true;
    }

    private void recordHistory(String customerId, String eventType, String reasonCd, LocalDateTime now) {
        HistDormancy hist = new HistDormancy();
        hist.setCustomerId(customerId);
        hist.setEventType(eventType);
        hist.setEventDt(now);
        hist.setReasonCd(reasonCd);
        histDormancyRepo.save(hist);
    }
}
