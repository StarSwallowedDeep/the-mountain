package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

/** 서버에서 생성하는 String PK의 UUID 형식을 한 곳에서 관리한다. */
@Service
@Transactional(readOnly = true)
public class StringIdGeneratorService {

    /** 기존 업무 코드 호환 형식: 접두사 + UUID 12자리 대문자 16진수. */
    @Transactional
    public String prefixedUuid(String prefix) {
        if (prefix == null || !prefix.matches("[A-Z]{2,8}")) {
            throw BusinessRuleException.badRequest("잘못된 UUID 접두사입니다.");
        }
        return prefix + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase(Locale.ROOT);
    }

}
