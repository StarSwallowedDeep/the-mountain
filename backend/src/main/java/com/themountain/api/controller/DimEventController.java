package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimEventRequest;
import com.themountain.api.dto.masterdata.DimEventResponse;
import com.themountain.api.service.EventMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/dim-event")
@RequiredArgsConstructor
public class DimEventController {
    private final EventMasterDataService service;

    @GetMapping
    public Page<DimEventResponse> list(Pageable pageable, @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listEvents(pageable, activeOnly);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimEventResponse> get(@PathVariable Long id) {
        return service.getEvent(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimEventResponse create(@Valid @RequestBody DimEventRequest request) {
        return service.createEvent(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimEventResponse> update(@PathVariable Long id, @Valid @RequestBody DimEventRequest request) {
        return service.updateEvent(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteEvent(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/image")
    public DimEventResponse uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return service.uploadEventImage(id, file);
    }

    @DeleteMapping("/{id}/image")
    public DimEventResponse deleteImage(@PathVariable Long id) {
        return service.deleteEventImage(id);
    }
}
