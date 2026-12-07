package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimAccount;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DimAccountResponse {
    private String accountId;
    private String accountName;
    private String accountType;
    private String accountCategory;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimAccountResponse from(DimAccount entity) {
        DimAccountResponse response = new DimAccountResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
