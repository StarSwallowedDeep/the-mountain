package com.themountain.api.controller.support;

import java.util.function.BooleanSupplier;
import org.springframework.http.ResponseEntity;

/**
 * Controller에서 반복되는 표준 응답 조립을 지원한다.
 * <p>삭제 여부 확인과 삭제 실행은 전달된 순서대로 호출하며,
 * 실제 Service 메서드 호출 및 트랜잭션 경계는 호출한 Service 프록시에 맡긴다.</p>
 * <p>오류 응답({"message": "..."})은 Controller에서 만들지 않고 Service 예외를 GlobalExceptionHandler가 변환한다.</p>
 */
public final class ControllerResponseSupport {

    private ControllerResponseSupport() {
    }

    /**
     * 대상이 없으면 404, 존재하고 삭제를 실행하면 204를 반환한다.
     * exists와 delete 공급자는 기존 호출 순서를 보존하도록 순차 실행된다.
     */
    public static ResponseEntity<Void> deleteIfExists(
            BooleanSupplier exists,
            Runnable delete
    ) {
        if (!exists.getAsBoolean()) {
            return ResponseEntity.notFound().build();
        }
        delete.run();
        return ResponseEntity.noContent().build();
    }
}
