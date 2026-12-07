package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactJournalEntry;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactJournalEntry 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactJournalEntryResponse {
    private Long entryId;
    private String journalId;
    private String accountId;
    private String accountName;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactJournalEntryResponse from(FactJournalEntry entity) {
        FactJournalEntryResponse response = new FactJournalEntryResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
