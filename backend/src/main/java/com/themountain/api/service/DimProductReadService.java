package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.masterdata.DimProductResponse;
import com.themountain.api.repository.DimProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DimProductReadService {
    private final DimProductRepository repository;

    public Page<DimProductResponse> list(Pageable pageable) {
        return ResponseNames.fillPage(repository.findAll(pageable).map(DimProductResponse::from));
    }

    public Optional<DimProductResponse> get(String id) {
        return ResponseNames.fillOptional(repository.findById(id).map(DimProductResponse::from));
    }
}
