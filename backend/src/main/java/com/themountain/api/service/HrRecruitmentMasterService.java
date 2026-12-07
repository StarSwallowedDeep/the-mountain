package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.hr.DimRecruitChannelResponse;
import com.themountain.api.dto.hr.DimTerminationReasonResponse;
import com.themountain.api.dto.hr.DimRecruitChannelRequest;
import com.themountain.api.dto.hr.DimTerminationReasonRequest;
import com.themountain.api.entity.DimRecruitChannel;
import com.themountain.api.entity.DimTerminationReason;
import com.themountain.api.repository.DimRecruitChannelRepository;
import com.themountain.api.repository.DimTerminationReasonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** 채용 채널 및 퇴직 사유 마스터와 기존 코드 발급을 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrRecruitmentMasterService {

    private final DimRecruitChannelRepository recruitChannelRepo;
    private final DimTerminationReasonRepository terminationReasonRepo;
    private final MasterCodeSequenceService codeSequenceService;

    @Transactional(readOnly = true)
    public Page<DimRecruitChannelResponse> getRecruitChannels(int page, int size) {
        return recruitChannelRepo.findAll(
                PageRequest.of(page, size)
        ).map(DimRecruitChannelResponse::from);
    }

    @Transactional
    public DimRecruitChannelResponse createRecruitChannel(DimRecruitChannelRequest req) {
        LocalDateTime now = LocalDateTime.now();

        // 채용 채널 ID 자동 생성 (CH001, CH002 ...)
        String channelId = codeSequenceService.nextCode("CH");

        DimRecruitChannel channel = new DimRecruitChannel();
        channel.setChannelId(channelId);
        channel.setChannelName(req.getChannelName());
        channel.setCreatedAt(now);
        channel.setUpdatedAt(now);

        return DimRecruitChannelResponse.from(recruitChannelRepo.save(channel));
    }

    @Transactional
    public DimRecruitChannelResponse updateRecruitChannel(
            String channelId,
            DimRecruitChannelRequest req
    ) {
        DimRecruitChannel channel = recruitChannelRepo.findById(channelId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "채용 채널을 찾을 수 없습니다: " + channelId
                ));

        channel.setChannelName(req.getChannelName());
        channel.setUpdatedAt(LocalDateTime.now());

        return DimRecruitChannelResponse.from(recruitChannelRepo.save(channel));
    }

    @Transactional
    public void deleteRecruitChannel(String channelId) {
        if (!recruitChannelRepo.existsById(channelId)) {
            throw BusinessRuleException.notFound(
                    "채용 채널을 찾을 수 없습니다: " + channelId
            );
        }

        recruitChannelRepo.deleteById(channelId);
    }

    @Transactional(readOnly = true)
    public Page<DimTerminationReasonResponse> getTerminationReasons(
            int page,
            int size
    ) {
        return terminationReasonRepo.findAll(
                PageRequest.of(page, size)
        ).map(DimTerminationReasonResponse::from);
    }

    @Transactional
    public DimTerminationReasonResponse createTerminationReason(
            DimTerminationReasonRequest req
    ) {
        LocalDateTime now = LocalDateTime.now();

        // 퇴직 사유 코드 자동 생성 (TR001, TR002 ...)
        String reasonCode = codeSequenceService.nextCode("TR");

        DimTerminationReason reason = new DimTerminationReason();
        reason.setReasonCode(reasonCode);
        reason.setReasonName(req.getReasonName());
        reason.setCategory(req.getCategory());
        reason.setCreatedAt(now);
        reason.setUpdatedAt(now);

        return DimTerminationReasonResponse.from(terminationReasonRepo.save(reason));
    }

    @Transactional
    public DimTerminationReasonResponse updateTerminationReason(
            String reasonCode,
            DimTerminationReasonRequest req
    ) {
        DimTerminationReason reason = terminationReasonRepo.findById(reasonCode)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "퇴직 사유를 찾을 수 없습니다: " + reasonCode
                ));

        reason.setReasonName(req.getReasonName());
        reason.setCategory(req.getCategory());
        reason.setUpdatedAt(LocalDateTime.now());

        return DimTerminationReasonResponse.from(terminationReasonRepo.save(reason));
    }

    @Transactional
    public void deleteTerminationReason(String reasonCode) {
        if (!terminationReasonRepo.existsById(reasonCode)) {
            throw BusinessRuleException.notFound(
                    "퇴직 사유를 찾을 수 없습니다: " + reasonCode
            );
        }

        terminationReasonRepo.deleteById(reasonCode);
    }

}
