package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimHomepageContentRequest;
import com.themountain.api.dto.masterdata.DimHomepageContentResponse;
import com.themountain.api.service.HomepageContentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/dim-homepage-content")
@RequiredArgsConstructor
public class HomepageContentController {
    private final HomepageContentService homepageContentService;

    @GetMapping
    public List<DimHomepageContentResponse> getAll() { return homepageContentService.getAll(); }

    @GetMapping("/{sectionCode}")
    public ResponseEntity<DimHomepageContentResponse> getBySectionCode(@PathVariable String sectionCode) {
        return ResponseEntity.ok(homepageContentService.getBySectionCode(sectionCode));
    }

    @PutMapping("/{sectionCode}")
    public ResponseEntity<DimHomepageContentResponse> update(@PathVariable String sectionCode,
                                                             @Valid @RequestBody DimHomepageContentRequest request) {
        return ResponseEntity.ok(homepageContentService.update(sectionCode, request));
    }

    @PostMapping("/hero-slides")
    public ResponseEntity<DimHomepageContentResponse> addHeroSlide() {
        return ResponseEntity.ok(homepageContentService.addHeroSlide());
    }

    @DeleteMapping("/{sectionCode}")
    public ResponseEntity<Void> deleteHeroSlide(@PathVariable String sectionCode) {
        homepageContentService.deleteHeroSlide(sectionCode);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset")
    public ResponseEntity<List<DimHomepageContentResponse>> resetAll() {
        return ResponseEntity.ok(homepageContentService.resetAll());
    }

    @PostMapping("/{sectionCode}/reset")
    public ResponseEntity<DimHomepageContentResponse> resetSection(@PathVariable String sectionCode) {
        return ResponseEntity.ok(homepageContentService.resetSection(sectionCode));
    }

    @PostMapping("/{sectionCode}/image")
    public ResponseEntity<DimHomepageContentResponse> uploadImage(@PathVariable String sectionCode,
                                                                  @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(homepageContentService.uploadImage(sectionCode, file));
    }

    @DeleteMapping("/{sectionCode}/image")
    public ResponseEntity<DimHomepageContentResponse> deleteImage(@PathVariable String sectionCode) {
        return ResponseEntity.ok(homepageContentService.deleteImage(sectionCode));
    }
}
