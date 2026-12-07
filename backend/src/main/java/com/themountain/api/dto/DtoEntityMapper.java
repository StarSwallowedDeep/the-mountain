package com.themountain.api.dto;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.BeanUtils;
import java.beans.PropertyDescriptor;
import java.util.Arrays;

/**
 * DTO와 Entity 사이에서 이름이 같은 JavaBean 프로퍼티를 매핑한다.
 * <p>
 * 두 매핑 메서드는 null 처리 의미가 서로 다르다.
 * <ul>
 *     <li>{@link #copyAllProperties(Object, Object)}는 null을 포함한 값을 복사한다.</li>
 *     <li>{@link #copyNonNullProperties(Object, Object)}는 null 값을 건너뛴다.</li>
 * </ul>
 * 이 클래스는 요청이 생성·전체 수정·부분 수정 중 어떤 의미인지 판단하지 않는다.
 * 호출부는 기존 API 계약과 업무 규칙에 맞는 메서드를 명시적으로 선택해야 한다.
 */
public final class DtoEntityMapper {
    private DtoEntityMapper() {}

    /**
     * null이 아닌 동일 이름의 읽기 가능/쓰기 가능 프로퍼티만 대상 객체에 복사한다.
     * source 프로퍼티가 null이면 target의 기존 값 또는 기본값(Entity 필드 초기값)을 유지한다.
     * 타입 호환 규칙은 {@link BeanUtils#copyProperties(Object, Object, String...)}와 같으며,
     * 대입할 수 없는 타입의 프로퍼티는 예외 없이 건너뛴다. 신규 Entity 생성(등록) 시 사용한다.
     */
    public static void copyNonNullProperties(Object source, Object target) {
        BeanWrapper src = new BeanWrapperImpl(source);
        String[] nullProperties = Arrays.stream(src.getPropertyDescriptors())
                .map(PropertyDescriptor::getName)
                .filter(name -> !"class".equals(name) && src.isReadableProperty(name) && src.getPropertyValue(name) == null)
                .toArray(String[]::new);
        BeanUtils.copyProperties(source, target, nullProperties);
    }

    /**
     * Spring {@link BeanUtils#copyProperties(Object, Object)}를 사용해 동일 이름의
     * 프로퍼티를 복사한다. source 값이 null인 프로퍼티도 target에 반영된다.
     */
    public static void copyAllProperties(Object source, Object target) {
        BeanUtils.copyProperties(source, target);
    }

    /** {@link #copyAllProperties(Object, Object)}와 같되 지정한 프로퍼티는 복사하지 않는다. */
    public static void copyAllProperties(Object source, Object target, String... ignoreProperties) {
        BeanUtils.copyProperties(source, target, ignoreProperties);
    }
}
