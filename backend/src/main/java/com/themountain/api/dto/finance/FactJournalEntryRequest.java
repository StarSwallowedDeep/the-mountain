package com.themountain.api.dto.finance;

import jakarta.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactJournalEntry;
import lombok.Data;
import java.math.BigDecimal;

/** FactJournalEntry 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactJournalEntryRequest {
    @NotBlank(message = "journalId은(는) 필수입니다.")
    private String journalId;
    @NotBlank(message = "accountId은(는) 필수입니다.")
    private String accountId;
    private BigDecimal debitAmount = BigDecimal.ZERO;
    private BigDecimal creditAmount = BigDecimal.ZERO;

    // 빈 칸은 0과 같은 뜻이라 null 이 들어오면 0으로 맞춘다(DB NOT NULL 오류 방지).
    public void setDebitAmount(BigDecimal debitAmount) {
        this.debitAmount = debitAmount == null ? BigDecimal.ZERO : debitAmount;
    }

    public void setCreditAmount(BigDecimal creditAmount) {
        this.creditAmount = creditAmount == null ? BigDecimal.ZERO : creditAmount;
    }

    public FactJournalEntry toEntity() {
        FactJournalEntry entity = new FactJournalEntry();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
