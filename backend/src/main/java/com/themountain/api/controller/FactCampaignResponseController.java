package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactCampaignResponseRequest;
import com.themountain.api.dto.crm.FactCampaignResponseResponse;
import com.themountain.api.service.CrmDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fact-campaign-response")
@RequiredArgsConstructor
public class FactCampaignResponseController {
    private final CrmDataService service;

    @GetMapping
    public Page<FactCampaignResponseResponse> list(Pageable pageable) { return service.listCampaignResponses(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<FactCampaignResponseResponse> get(@PathVariable Long id) {
        return service.getCampaignResponse(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public List<FactCampaignResponseResponse> create(@Valid @RequestBody FactCampaignResponseRequest request) { return service.createCampaignResponses(request); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteCampaignResponse(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
