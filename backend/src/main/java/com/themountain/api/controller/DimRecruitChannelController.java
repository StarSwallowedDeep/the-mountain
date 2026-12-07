package com.themountain.api.controller;

import com.themountain.api.dto.hr.DimRecruitChannelResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** DimRecruitChannel 조회 API. DB Entity를 직접 노출하지 않는다. */
@RestController
@RequestMapping("/api/dim-recruit-channel")
@RequiredArgsConstructor
public class DimRecruitChannelController {
    private final HrDataService service;

    @GetMapping
    public Page<DimRecruitChannelResponse> list(Pageable pageable) {
        return service.listRecruitChannels(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimRecruitChannelResponse> get(@PathVariable String id) {
        return service.getRecruitChannel(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
