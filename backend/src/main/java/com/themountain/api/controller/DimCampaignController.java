package com.themountain.api.controller;

import com.themountain.api.dto.crm.DimCampaignRequest;
import com.themountain.api.dto.crm.DimCampaignResponse;
import com.themountain.api.service.CrmDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-campaign")
@RequiredArgsConstructor
public class DimCampaignController {
    private final CrmDataService service;

    @GetMapping
    public Page<DimCampaignResponse> list(Pageable pageable) { return service.listCampaigns(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<DimCampaignResponse> get(@PathVariable Long id) {
        return service.getCampaign(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimCampaignResponse create(@Valid @RequestBody DimCampaignRequest request) { return service.createCampaign(request); }

    @PutMapping("/{id}")
    public ResponseEntity<DimCampaignResponse> update(@PathVariable Long id, @Valid @RequestBody DimCampaignRequest request) {
        return service.updateCampaign(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteCampaign(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
