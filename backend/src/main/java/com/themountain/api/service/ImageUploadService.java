package com.themountain.api.service;

import com.themountain.api.dto.masterdata.DimProductResponse;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimProductRepository;
import java.io.IOException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/** 상품 이미지 파일 처리와 상품 이미지 경로 갱신을 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ImageUploadService {
    private final DimProductRepository productRepository;
    private final ImageService imageService;

    /** 상품 이미지를 /uploads/products/ 에 저장하고 기존 이미지를 교체한다. (JPG/PNG/WEBP) */
    @Transactional
    public DimProductResponse uploadProductImage(String productId, MultipartFile file) {
        if (file == null || file.isEmpty()) throw BusinessRuleException.badRequest("이미지 파일을 선택해 주세요.");
        String extension = imageService.allowedExtension(file.getContentType());
        if (extension == null) throw BusinessRuleException.badRequest("JPG, PNG, WEBP 이미지만 업로드할 수 있습니다.");
        DimProduct product = productRepository.findById(productId)
                .orElseThrow(() -> BusinessRuleException.notFound("상품을 찾을 수 없습니다."));

        String filename = productId + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
        String imageUrl;
        try {
            imageUrl = imageService.saveFile("products", filename, file);
        } catch (IOException e) {
            throw new BusinessRuleException(HttpStatus.INTERNAL_SERVER_ERROR, "이미지 파일 저장에 실패했습니다.", e);
        }

        String previousImageUrl = product.getImageUrl();
        product.setImageUrl(imageUrl);
        DimProduct saved = productRepository.save(product);
        imageService.deleteImageFile(previousImageUrl);
        return DimProductResponse.from(saved);
    }

    @Transactional
    public DimProductResponse deleteProductImage(String productId) {
        DimProduct product = productRepository.findById(productId)
                .orElseThrow(() -> BusinessRuleException.notFound("상품을 찾을 수 없습니다."));
        imageService.deleteImageFile(product.getImageUrl());
        product.setImageUrl(null);
        return DimProductResponse.from(productRepository.save(product));
    }
}
