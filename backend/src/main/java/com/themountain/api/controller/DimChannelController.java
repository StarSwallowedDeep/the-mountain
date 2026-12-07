package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimChannelRequest;
import com.themountain.api.dto.masterdata.DimChannelResponse;
import com.themountain.api.service.MasterCodeDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-channel")
@RequiredArgsConstructor
public class DimChannelController {
    private final MasterCodeDataService service;

    @GetMapping
    public Page<DimChannelResponse> list(Pageable pageable) {
        return service.listChannels(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimChannelResponse> get(@PathVariable String id) {
        return service.getChannel(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimChannelResponse create(@Valid @RequestBody DimChannelRequest request) {
        return service.createChannel(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimChannelResponse> update(@PathVariable String id, @Valid @RequestBody DimChannelRequest request) {
        return service.updateChannel(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deleteChannel(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
