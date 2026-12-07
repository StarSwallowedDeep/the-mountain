package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.hr.DimJobResponse;
import com.themountain.api.dto.hr.DimPositionResponse;
import com.themountain.api.dto.hr.DimJobRequest;
import com.themountain.api.dto.hr.DimPositionRequest;
import com.themountain.api.entity.DimJob;
import com.themountain.api.entity.DimPosition;
import com.themountain.api.repository.DimJobRepository;
import com.themountain.api.repository.DimPositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** 직무 및 직급 마스터의 조회와 CRUD 처리를 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrJobPositionMasterService {

    private final DimJobRepository jobRepo;
    private final DimPositionRepository positionRepo;

    @Transactional(readOnly = true)
    public Page<DimJobResponse> getJobs(int page, int size) {
        return jobRepo.findAll(
                PageRequest.of(page, size)
        ).map(DimJobResponse::from);
    }

    @Transactional
    public DimJobResponse createJob(DimJobRequest req) {
        LocalDateTime now = LocalDateTime.now();

        DimJob job = new DimJob();
        job.setJobName(req.getJobName());
        job.setCreatedAt(now);
        job.setUpdatedAt(now);

        return DimJobResponse.from(jobRepo.save(job));
    }

    @Transactional
    public DimJobResponse updateJob(Long jobId, DimJobRequest req) {
        DimJob job = jobRepo.findById(jobId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "직무를 찾을 수 없습니다: " + jobId
                ));

        job.setJobName(req.getJobName());
        job.setUpdatedAt(LocalDateTime.now());

        return DimJobResponse.from(jobRepo.save(job));
    }

    @Transactional
    public void deleteJob(Long jobId) {
        if (!jobRepo.existsById(jobId)) {
            throw BusinessRuleException.notFound(
                    "직무를 찾을 수 없습니다: " + jobId
            );
        }

        jobRepo.deleteById(jobId);
    }

    @Transactional(readOnly = true)
    public Page<DimPositionResponse> getPositions(int page, int size) {
        return positionRepo.findAll(
                PageRequest.of(page, size)
        ).map(DimPositionResponse::from);
    }

    @Transactional
    public DimPositionResponse createPosition(DimPositionRequest req) {
        LocalDateTime now = LocalDateTime.now();

        DimPosition pos = new DimPosition();

        // positionId는 DB IDENTITY 전략으로 자동 생성
        pos.setPositionName(req.getPositionName());
        pos.setPositionLevel(req.getPositionLevel());
        pos.setCreatedAt(now);
        pos.setUpdatedAt(now);

        return DimPositionResponse.from(positionRepo.save(pos));
    }

    @Transactional
    public DimPositionResponse updatePosition(
            Long positionId,
            DimPositionRequest req
    ) {
        DimPosition pos = positionRepo.findById(positionId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "직급을 찾을 수 없습니다: " + positionId
                ));

        pos.setPositionName(req.getPositionName());
        pos.setPositionLevel(req.getPositionLevel());
        pos.setUpdatedAt(LocalDateTime.now());

        return DimPositionResponse.from(positionRepo.save(pos));
    }

    @Transactional
    public void deletePosition(Long positionId) {
        if (!positionRepo.existsById(positionId)) {
            throw BusinessRuleException.notFound(
                    "직급을 찾을 수 없습니다: " + positionId
            );
        }

        positionRepo.deleteById(positionId);
    }

}
