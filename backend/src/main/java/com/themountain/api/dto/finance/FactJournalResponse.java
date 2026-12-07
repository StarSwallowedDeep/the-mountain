package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactJournal;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactJournal 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactJournalResponse {
    private String journalId;
    private LocalDate journalDate;
    private String description;
    private String costCenterId;
    private String costCenterName;
    private String status;
    private LocalDateTime confirmedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactJournalResponse from(FactJournal entity) {
        FactJournalResponse response = new FactJournalResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
