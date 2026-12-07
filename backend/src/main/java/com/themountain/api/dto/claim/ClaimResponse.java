package com.themountain.api.dto.claim;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClaimResponse {

    private Long claimId;
    private String claimType;
    private String status;
    private String message;
}
