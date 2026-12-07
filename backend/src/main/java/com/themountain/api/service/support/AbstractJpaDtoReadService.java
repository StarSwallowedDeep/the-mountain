package com.themountain.api.service.support;

import java.util.Optional;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/** 등록·수정·삭제 API가 없는 조회 전용 리소스의 Response DTO 매핑을 제공한다. */
@Transactional(readOnly = true)
public abstract class AbstractJpaDtoReadService<E, ID, RESPONSE> {
    private final JpaRepository<E, ID> repository;
    private final Function<E, RESPONSE> responseMapper;

    protected AbstractJpaDtoReadService(
            JpaRepository<E, ID> repository,
            Function<E, RESPONSE> responseMapper
    ) {
        this.repository = repository;
        this.responseMapper = responseMapper;
    }

    public Page<RESPONSE> list(Pageable pageable) {
        return ResponseNames.fillPage(repository.findAll(pageable).map(responseMapper));
    }

    public Optional<RESPONSE> get(ID id) {
        return ResponseNames.fillOptional(repository.findById(id).map(responseMapper));
    }
}
