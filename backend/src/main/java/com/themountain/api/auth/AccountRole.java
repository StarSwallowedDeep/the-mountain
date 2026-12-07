package com.themountain.api.auth;

import java.util.List;

/** 직원 계정 역할 값. 허용 역할 목록과 비교 값은 이 클래스만 사용한다. */
public final class AccountRole {

    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String MANAGER = "MANAGER";
    public static final String STAFF = "STAFF";

    public static final List<String> ALL = List.of(SUPER_ADMIN, MANAGER, STAFF);

    private AccountRole() {
    }
}