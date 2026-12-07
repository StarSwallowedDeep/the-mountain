package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimProductMasterRequest;
import com.themountain.api.dto.masterdata.DimProductMasterResponse;
import com.themountain.api.service.DimProductMasterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/product-masters")
@RequiredArgsConstructor
public class DimProductMasterController {
    private final DimProductMasterService masterService;

    @GetMapping
    public List<DimProductMasterResponse> getAll() { return masterService.getAll(); }

    /** 어드민 목록 화면용 페이지 조회(검색어·기간·정렬·페이지 크기 지원) */
    @GetMapping("/page")
    public org.springframework.data.domain.Page<DimProductMasterResponse> getPage(org.springframework.data.domain.Pageable pageable) {
        return masterService.getPage(pageable);
    }

    @GetMapping("/new")
    public List<DimProductMasterResponse> getNew(@RequestParam(defaultValue = "8") int limit) {
        return masterService.getNew(limit);
    }

    @GetMapping("/best")
    public List<DimProductMasterResponse> getBest(@RequestParam(defaultValue = "4") int limit) {
        return masterService.getBest(limit);
    }

    @GetMapping("/{masterProductId}")
    public DimProductMasterResponse getById(@PathVariable String masterProductId) {
        return masterService.getById(masterProductId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DimProductMasterResponse create(@Valid @RequestBody DimProductMasterRequest request) {
        return masterService.create(request);
    }

    @PutMapping("/{masterProductId}")
    public DimProductMasterResponse update(@PathVariable String masterProductId,
                                           @Valid @RequestBody DimProductMasterRequest request) {
        return masterService.update(masterProductId, request);
    }

    @DeleteMapping("/{masterProductId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String masterProductId) { masterService.delete(masterProductId); }
}
