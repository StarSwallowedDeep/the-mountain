package com.themountain.api.service.support;

import java.util.Optional;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * 공통 조회·등록 흐름에 Request/Response DTO 변환을 적용하는 기반 Service.
 * <p>
 * {@link #list(Pageable)}, {@link #get(Object)}, {@link #create(Object)}는 DTO 경계를 사용한다.
 * 이 클래스는 DTO 기반 수정 및 삭제 메서드는 제공하지 않으며,
 * {@link AbstractJpaCrudService}에서 상속한 Entity 중심 CRUD 메서드는 그대로 유지한다.
 * 업무별 수정·삭제 규칙은 각 도메인 Service에서 명시적으로 구현한다.
 * </p>
 *
 * @param <E> Entity 유형
 * @param <ID> Entity 식별자 유형
 * @param <REQUEST> 등록 요청 DTO 유형
 * @param <RESPONSE> 조회·응답 DTO 유형
 */
public abstract class AbstractJpaDtoCrudService<E, ID, REQUEST, RESPONSE>
        extends AbstractJpaCrudService<E, ID> {
    private final Function<REQUEST, E> requestMapper;
    private final Function<E, RESPONSE> responseMapper;

    protected AbstractJpaDtoCrudService(
            JpaRepository<E, ID> repository,
            Function<REQUEST, E> requestMapper,
            Function<E, RESPONSE> responseMapper
    ) {
        super(repository);
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    /** Entity 페이지를 Response DTO 페이지로 변환한다. 응답 DTO에 이름 필드가 있으면 함께 채운다. */
    public Page<RESPONSE> list(Pageable pageable) {
        return ResponseNames.fillPage(super.findAll(pageable).map(responseMapper));
    }

    /** Entity 조회 결과를 Response DTO로 변환한다. */
    public Optional<RESPONSE> get(ID id) {
        return ResponseNames.fillOptional(super.findById(id).map(responseMapper));
    }

    /** Request DTO를 Entity로 변환해 저장하고 Response DTO로 반환한다. */
    @Transactional
    public RESPONSE create(REQUEST request) {
        validate(request);
        return ResponseNames.fillOne(responseMapper.apply(super.save(requestMapper.apply(request))));
    }

    /** 저장 전에 요청의 참조 ID 등 업무 규칙을 검증한다. 기본 구현은 아무것도 하지 않는다. */
    protected void validate(REQUEST request) {
    }
}
