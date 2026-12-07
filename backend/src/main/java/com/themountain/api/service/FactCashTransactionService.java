package com.themountain.api.service;

import com.themountain.api.dto.finance.FactCashTransactionRequest;
import com.themountain.api.dto.finance.FactCashTransactionResponse;
import com.themountain.api.entity.FactCashTransaction;
import com.themountain.api.repository.FactCashTransactionRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import org.springframework.stereotype.Service;

/** FactCashTransaction의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactCashTransactionService extends AbstractJpaDtoCrudService<FactCashTransaction, Long, FactCashTransactionRequest, FactCashTransactionResponse> {
    private final MasterReferences refs;

    public FactCashTransactionService(FactCashTransactionRepository repository, MasterReferences refs) {
        super(repository, FactCashTransactionRequest::toEntity, FactCashTransactionResponse::from);
        this.refs = refs;
    }

    @Override
    protected void validate(FactCashTransactionRequest request) {
        refs.account(request.getAccountId());
        refs.organization(request.getOrgId());
    }
}
