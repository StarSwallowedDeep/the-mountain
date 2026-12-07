package com.themountain.api.service.support;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Entity 중심 CRUD 작업의 공통 Repository 접근을 제공하는 기반 Service.
 * <p>
 * 조회 메서드는 클래스 수준의 read-only 트랜잭션 기본값을 사용하고,
 * 저장 및 삭제 메서드는 쓰기 트랜잭션으로 실행한다.
 * DTO 변환, ID 생성 및 도메인별 업무 규칙은 하위 Service가 담당한다.
 * </p>
 *
 * @param <E> Entity 유형
 * @param <ID> Entity 식별자 유형
 */
@Transactional(readOnly = true)
public abstract class AbstractJpaCrudService<E, ID> {
    private final JpaRepository<E, ID> repository;

    protected AbstractJpaCrudService(JpaRepository<E, ID> repository) {
        this.repository = repository;
    }

    /** Pageable 조건으로 Entity 페이지를 조회한다. */
    public Page<E> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    /** 식별자로 Entity를 조회한다. */
    public Optional<E> findById(ID id) {
        return repository.findById(id);
    }

    /** Entity를 저장한다. */
    @Transactional
    public E save(E entity) {
        return repository.save(entity);
    }

    /** 식별자에 해당하는 Entity가 존재하는지 확인한다. */
    public boolean existsById(ID id) {
        return repository.existsById(id);
    }

    /** 식별자에 해당하는 Entity를 삭제한다. */
    @Transactional
    public void deleteById(ID id) {
        repository.deleteById(id);
    }
}
