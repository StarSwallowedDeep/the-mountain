package com.themountain.api.dto.system;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.SysLoginAccount;
import lombok.Data;
import java.time.LocalDateTime;

/** SysLoginAccount 조회 응답. 비밀번호 해시는 포함하지 않는다. */
@Data
public class SysLoginAccountResponse {
    private String accountId;
    private String accountType;
    private String refId;
    private String email;
    private String status;
    private String role;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SysLoginAccountResponse from(SysLoginAccount entity) {
        SysLoginAccountResponse response = new SysLoginAccountResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
