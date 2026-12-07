package com.themountain.api.service.support;

import com.themountain.api.dto.DtoEntityMapper;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 마스터 데이터 Service에서 반복되는 Repository 조회·저장 흐름을 지원한다.
 * <p>
 * 이 유틸리티는 자체 트랜잭션 경계를 만들지 않는다. 호출하는 Service가
 * 읽기/쓰기 메서드의 트랜잭션을 선언하고, 도메인별 ID 생성 및 준비 로직을 전달한다.
 * </p>
 */
public final class MasterCrudSupport {
    private MasterCrudSupport() {
    }

    /** Entity 페이지를 지정한 Response 타입으로 변환한다. */
    public static <E, ID, R> Page<R> page(
            JpaRepository<E, ID> repository,
            Pageable pageable,
            Function<E, R> mapper
    ) {
        return repository.findAll(pageable).map(mapper);
    }

    /** 식별자로 조회한 Entity를 Response 타입으로 변환한다. */
    public static <E, ID, R> Optional<R> get(
            JpaRepository<E, ID> repository,
            ID id,
            Function<E, R> mapper
    ) {
        return repository.findById(id).map(mapper);
    }

    /**
     * Request를 새 Entity에 매핑하고, 저장 전 준비 작업을 수행한 뒤 저장한다.
     * 매핑은 {@code copyNonNullProperties} 의미를 사용하므로 Request의 null은 Entity 기본값을 덮어쓰지 않는다.
     */
    public static <E, ID, REQ, R> R create(
            JpaRepository<E, ID> repository,
            REQ request,
            Supplier<E> factory,
            Consumer<E> prepare,
            Function<E, R> mapper
    ) {
        E entity = factory.get();
        DtoEntityMapper.copyNonNullProperties(request, entity);
        prepare.accept(entity);
        return mapper.apply(repository.save(entity));
    }

    /**
     * 기존 Entity를 조회해 Request 전체(null 포함)를 덮어쓴 뒤 저장한다.
     * <p>
     * 전체 수정(PUT) 의미는 유지하되, Request에 없는 서버 관리 값인
     * {@code createdAt}은 복사하지 않아 기존 값이 보존된다.
     * {@code updatedAt}은 {@code AuditTimestampListener}가 갱신한다.
     * factory 인자는 기존 호출부 호환을 위해 남겨 두며 사용하지 않는다.
     * </p>
     *
     * @return 대상 ID가 없으면 empty, 존재하면 저장 결과를 Response로 변환한 Optional
     */
    public static <E, ID, REQ, R> Optional<R> update(
            JpaRepository<E, ID> repository,
            ID id,
            REQ request,
            Supplier<E> factory,
            BiConsumer<E, ID> idSetter,
            Function<E, R> mapper
    ) {
        return repository.findById(id).map(entity -> {
            DtoEntityMapper.copyAllProperties(request, entity, "createdAt");
            idSetter.accept(entity, id);
            return mapper.apply(repository.save(entity));
        });
    }

    /** 식별자가 존재하는 경우 삭제하고 true를 반환한다. */
    public static <E, ID> boolean delete(JpaRepository<E, ID> repository, ID id) {
        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }
}
