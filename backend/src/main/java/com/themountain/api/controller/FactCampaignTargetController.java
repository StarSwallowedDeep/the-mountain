package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactCampaignTargetRequest;
import com.themountain.api.dto.crm.FactCampaignTargetResponse;
import com.themountain.api.service.CrmDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fact-campaign-target")
@RequiredArgsConstructor
public class FactCampaignTargetController {
    private final CrmDataService service;

    @GetMapping
    public Page<FactCampaignTargetResponse> list(Pageable pageable) { return service.listCampaignTargets(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<FactCampaignTargetResponse> get(@PathVariable Long id) {
        return service.getCampaignTarget(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public List<FactCampaignTargetResponse> create(@Valid @RequestBody FactCampaignTargetRequest request) { return service.createCampaignTargets(request); }

    @GetMapping("/by-campaign")
    public Page<FactCampaignTargetResponse> listByCampaign(@RequestParam Long campaignId, @RequestParam(required = false) String q, Pageable pageable) {
        return service.listCampaignTargetsOf(campaignId, q, pageable);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteCampaignTarget(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
