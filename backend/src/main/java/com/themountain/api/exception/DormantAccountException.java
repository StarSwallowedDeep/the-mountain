package com.themountain.api.exception;

/** 휴면 고객 계정이 올바른 아이디·비밀번호로 로그인했을 때, 화면이 활성화 확인을 받도록 알리는 예외(403, requiresReactivation). */
public class DormantAccountException extends RuntimeException {

    public DormantAccountException(String message) {
        super(message);
    }
}
