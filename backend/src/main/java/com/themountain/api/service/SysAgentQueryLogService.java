package com.themountain.api.service;

import com.themountain.api.dto.system.SysAgentQueryLogRequest;
import com.themountain.api.dto.system.SysAgentQueryLogResponse;
import com.themountain.api.entity.SysAgentQueryLog;
import com.themountain.api.repository.SysAgentQueryLogRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import org.springframework.stereotype.Service;

/** SysAgentQueryLog의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class SysAgentQueryLogService extends AbstractJpaDtoCrudService<SysAgentQueryLog, Long, SysAgentQueryLogRequest, SysAgentQueryLogResponse> {
    public SysAgentQueryLogService(SysAgentQueryLogRepository repository) {
        super(repository, SysAgentQueryLogRequest::toEntity, SysAgentQueryLogResponse::from);
    }
}
