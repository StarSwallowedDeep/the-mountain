package com.themountain.api.service;

import com.themountain.api.dto.system.SysAgentResponseRuleRequest;
import com.themountain.api.dto.system.SysAgentResponseRuleResponse;
import com.themountain.api.entity.SysAgentResponseRule;
import com.themountain.api.repository.SysAgentResponseRuleRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** AI Agent 응답 규칙의 CRUD와 기존 RULE 식별자 생성을 담당한다. */
@Service
public class SysAgentResponseRuleService extends AbstractJpaDtoCrudService<
        SysAgentResponseRule, String, SysAgentResponseRuleRequest, SysAgentResponseRuleResponse> {
    private final SysAgentResponseRuleRepository repository;
    private final StringIdGeneratorService idGenerator;

    public SysAgentResponseRuleService(
            SysAgentResponseRuleRepository repository,
            StringIdGeneratorService idGenerator
    ) {
        super(repository, SysAgentResponseRuleRequest::toEntity, SysAgentResponseRuleResponse::from);
        this.repository = repository;
        this.idGenerator = idGenerator;
    }

    @Transactional
    @Override
    public SysAgentResponseRuleResponse create(SysAgentResponseRuleRequest request) {
        SysAgentResponseRule entity = request.toEntity();
        entity.setRuleId(idGenerator.prefixedUuid("RULE"));
        return SysAgentResponseRuleResponse.from(repository.save(entity));
    }
}
