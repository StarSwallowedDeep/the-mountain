package com.themountain.api.service;

import com.themountain.api.dto.finance.DimAccountRequest;
import com.themountain.api.dto.finance.DimAccountResponse;
import com.themountain.api.entity.DimAccount;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimAccountRepository;
import com.themountain.api.service.support.ProfitLossAccountRules;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinanceMasterDataService {
    private final DimAccountRepository accountRepository;
    private final MasterCodeSequenceService codeSequenceService;

    public Page<DimAccountResponse> listAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable).map(DimAccountResponse::from);
    }

    public Optional<DimAccountResponse> getAccount(String id) {
        return accountRepository.findById(id).map(DimAccountResponse::from);
    }

    @Transactional
    public DimAccountResponse createAccount(DimAccountRequest request) {
        String type = request.getAccountType().trim();
        String category = normalizeAccountCategory(type, request.getAccountCategory());

        final String accountId;
        try {
            accountId = codeSequenceService.nextAccountId(type, category);
        } catch (IllegalArgumentException ex) {
            throw BusinessRuleException.badRequest(ex.getMessage());
        }

        LocalDateTime now = LocalDateTime.now();
        DimAccount entity = new DimAccount();
        entity.setAccountId(accountId);
        entity.setAccountName(request.getAccountName().trim());
        entity.setAccountType(type);
        entity.setAccountCategory(category);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return DimAccountResponse.from(accountRepository.save(entity));
    }

    @Transactional
    public DimAccountResponse updateAccount(String id, DimAccountRequest request) {
        DimAccount existing = accountRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("계정을 찾을 수 없습니다."));

        String requestedType = request.getAccountType().trim();
        String requestedCategory = normalizeAccountCategory(requestedType, request.getAccountCategory());
        String existingCategory = normalizeAccountCategory(existing.getAccountType(), existing.getAccountCategory());

        // 계정 유형/비용 분류는 자동 생성된 계정 코드 접두사와 연결되므로 기존 ID에서 변경하지 않는다.
        if (!existing.getAccountType().equals(requestedType)
                || !Objects.equals(existingCategory, requestedCategory)) {
            throw BusinessRuleException.badRequest("계정 ID에 반영된 유형과 비용 분류는 수정할 수 없습니다. 변경이 필요하면 새 계정을 등록해 주세요.");
        }

        existing.setAccountName(request.getAccountName().trim());
        existing.setUpdatedAt(LocalDateTime.now());
        return DimAccountResponse.from(accountRepository.save(existing));
    }

    private String normalizeAccountCategory(String accountType, String accountCategory) {
        String type = accountType == null ? "" : accountType.trim().toUpperCase(Locale.ROOT);
        // 매출 계정도 손익 항목(영업수익/영업외수익)을 나누므로 분류를 저장한다. 자산·부채·자본은 분류 없음.
        if (ProfitLossAccountRules.isRevenueType(accountType)) {
            String c = accountCategory == null ? "" : accountCategory.trim().toUpperCase(Locale.ROOT);
            return c.equals("영업외수익") || c.equals("NOI")
                    ? ProfitLossAccountRules.CATEGORY_NON_OPERATING_INCOME
                    : ProfitLossAccountRules.CATEGORY_OPERATING_REVENUE;
        }
        boolean expense = "비용".equals(accountType) || "판관비".equals(accountType)
                || "EXPENSE".equals(type) || "GEN".equals(type);
        if (!expense) return null;
        return accountCategory == null || accountCategory.isBlank() ? "GEN" : accountCategory.trim();
    }

    @Transactional
    public void deleteAccount(String id) {
        if (!accountRepository.existsById(id)) {
            throw BusinessRuleException.notFound("계정을 찾을 수 없습니다.");
        }
        accountRepository.deleteById(id);
    }
}
