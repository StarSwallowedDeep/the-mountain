package com.themountain.api.entity;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 모든 Entity의 {@code createdAt}/{@code updatedAt}을 서버에서 채운다.
 * <p>
 * 등록 시 값이 비어 있으면 현재 시각으로 채우고(배치 적재 등에서 명시한 값은 유지),
 * 수정 시에는 {@code updatedAt}을 항상 현재 시각으로 갱신한다.
 * {@code created_at} 컬럼은 각 Entity에서 {@code updatable = false}로 선언되어
 * 수정 경로에서 DB 값이 덮어써지지 않는다.
 * </p>
 */
public class AuditTimestampListener {
    private static final Map<Class<?>, Optional<Field>> CREATED = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Optional<Field>> UPDATED = new ConcurrentHashMap<>();

    @PrePersist
    public void onCreate(Object entity) {
        LocalDateTime now = LocalDateTime.now();
        setIfNull(field(CREATED, entity.getClass(), "createdAt"), entity, now);
        setIfNull(field(UPDATED, entity.getClass(), "updatedAt"), entity, now);
    }

    @PreUpdate
    public void onUpdate(Object entity) {
        field(UPDATED, entity.getClass(), "updatedAt").ifPresent(f -> set(f, entity, LocalDateTime.now()));
    }

    private static Optional<Field> field(Map<Class<?>, Optional<Field>> cache, Class<?> type, String name) {
        return cache.computeIfAbsent(type, t -> {
            for (Class<?> c = t; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(name);
                    if (f.getType() != LocalDateTime.class) return Optional.empty();
                    f.setAccessible(true);
                    return Optional.of(f);
                } catch (NoSuchFieldException ignored) {
                    // 상위 클래스에서 계속 찾는다.
                }
            }
            return Optional.empty();
        });
    }

    private static void setIfNull(Optional<Field> field, Object entity, LocalDateTime value) {
        field.ifPresent(f -> {
            try {
                if (f.get(entity) == null) f.set(entity, value);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("타임스탬프 필드 접근 실패: " + f, e);
            }
        });
    }

    private static void set(Field f, Object entity, LocalDateTime value) {
        try {
            f.set(entity, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("타임스탬프 필드 접근 실패: " + f, e);
        }
    }
}
