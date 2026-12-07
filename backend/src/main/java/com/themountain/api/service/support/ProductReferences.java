package com.themountain.api.service.support;

import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimBrandRepository;
import com.themountain.api.repository.DimCategoryRepository;
import com.themountain.api.repository.DimCollectionRepository;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.DimProductStyleRepository;
import com.themountain.api.repository.DimSeasonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Optional;

/**
 * 상품 영역에서 자주 쓰는 참조 검증을 이름으로 묶어 둔다.
 * 서비스는 저장 전에 필요한 메서드만 호출한다. 값이 비어 있으면 검사하지 않는다.
 */
@Component
@RequiredArgsConstructor
public class ProductReferences {
    private final ReferenceValidator validator;
    private final DimBrandRepository brandRepository;
    private final DimCategoryRepository categoryRepository;
    private final DimSeasonRepository seasonRepository;
    private final DimCollectionRepository collectionRepository;
    private final DimProductStyleRepository styleRepository;
    private final DimProductRepository productRepository;

    public void brand(Long id) { validator.check(brandRepository, id, "브랜드"); }
    public void category(Long id) { validator.check(categoryRepository, id, "카테고리"); }
    /** 상품·스타일에 지정하는 카테고리. 하위 중분류가 있는 대분류는 선택할 수 없다. */
    public void productCategory(Long id) {
        category(id);
        if (id != null && categoryRepository.existsByParentCategoryId(id)) {
            throw BusinessRuleException.badRequest("하위 중분류가 있는 대분류는 선택할 수 없습니다. 중분류를 선택해주세요.");
        }
    }
    public void season(String id) { validator.check(seasonRepository, id, "시즌"); }
    public void collection(Long id) { validator.check(collectionRepository, id, "컬렉션"); }
    public void style(String styleCode) { validator.check(styleRepository, styleCode, "상품 스타일"); }
    /** 마스터·SKU의 브랜드는 스타일에서 물려받는다. 스타일이 없으면 400. */
    public Long styleBrandId(String styleCode) {
        if (styleCode == null || styleCode.isBlank()) {
            throw BusinessRuleException.badRequest("선택한 상품 스타일을 찾을 수 없습니다.");
        }
        return styleRepository.findById(styleCode)
                .orElseThrow(() -> BusinessRuleException.badRequest("선택한 상품 스타일을 찾을 수 없습니다."))
                .getBrandId();
    }
    public void product(String productId) { validator.check(productRepository, productId, "상품"); }
    /** 마스터의 카테고리는 스타일에서 물려받는다. 스타일이 없으면 400. */
    public Long styleCategoryId(String styleCode) {
        if (styleCode == null || styleCode.isBlank()) {
            throw BusinessRuleException.badRequest("선택한 상품 스타일을 찾을 수 없습니다.");
        }
        return styleRepository.findById(styleCode)
                .orElseThrow(() -> BusinessRuleException.badRequest("선택한 상품 스타일을 찾을 수 없습니다."))
                .getCategoryId();
    }
    /** 스타일에 컬렉션이 있으면 그 컬렉션의 시즌 ID, 없으면 null. 마스터·SKU의 시즌은 이 값과 같아야 한다. */
    public String styleSeasonId(String styleCode) {
        if (styleCode == null || styleCode.isBlank()) return null;
        return styleRepository.findById(styleCode)
                .map(style -> style.getCollectionId())
                .flatMap(collectionId -> collectionId == null ? Optional.empty() : collectionRepository.findById(collectionId))
                .map(collection -> collection.getSeasonId())
                .orElse(null);
    }
    /** 비용 계산처럼 SKU에 딸린 기록의 카테고리는 SKU에서 물려받는다. SKU가 없으면 400. */
    public Long productCategoryId(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> BusinessRuleException.badRequest("존재하지 않는 상품입니다: " + productId))
                .getCategoryId();
    }
}
