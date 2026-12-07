package com.themountain.api.service.support;

import com.themountain.api.exception.BusinessRuleException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

/**
 * 다른 마스터를 가리키는 ID(FK 성격의 값)가 실제로 존재하는지 확인한다.
 * 엔티티에 DB 외래키가 없으므로 저장 전에 서비스에서 이 검증기를 호출한다.
 */
@Component
public class ReferenceValidator {

    /** 값이 비어 있으면 검사하지 않는다(필수 여부는 Request의 @NotNull/@NotBlank가 판단한다). */
    public <ID> void check(JpaRepository<?, ID> repository, ID id, String targetName) {
        if (id == null) {
            return;
        }
        if (id instanceof String text && text.isBlank()) {
            return;
        }
        if (!repository.existsById(id)) {
            throw BusinessRuleException.badRequest("선택한 " + targetName + "을(를) 찾을 수 없습니다.");
        }
    }

}
