package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.masterdata.DimCategoryRequest;
import com.themountain.api.dto.masterdata.DimProductColorRequest;
import com.themountain.api.dto.masterdata.DimProductSizeRequest;
import com.themountain.api.dto.masterdata.DimSeasonRequest;
import com.themountain.api.dto.masterdata.DimCategoryResponse;
import com.themountain.api.dto.masterdata.DimSeasonResponse;
import com.themountain.api.dto.masterdata.DimProductColorResponse;
import com.themountain.api.dto.masterdata.DimProductSizeResponse;
import com.themountain.api.entity.DimCategory;
import com.themountain.api.entity.DimProductColor;
import com.themountain.api.entity.DimProductSize;
import com.themountain.api.entity.DimSeason;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimCategoryRepository;
import com.themountain.api.repository.DimProductColorRepository;
import com.themountain.api.repository.DimProductSizeRepository;
import com.themountain.api.repository.DimSeasonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import com.themountain.api.service.support.NameUniqueness;
import java.util.Objects;

/**
 * 상품 마스터의 생성·수정·삭제 업무 규칙을 서비스 계층에서 관리한다.
 * Controller는 HTTP 입력/응답만 담당하고, Request DTO를 Entity로 명시적으로 매핑한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductMasterDataService {
    private final NameUniqueness nameUniqueness;
    private final DimCategoryRepository categoryRepository;
    private final DimSeasonRepository seasonRepository;
    private final DimProductColorRepository colorRepository;
    private final DimProductSizeRepository sizeRepository;

    public Page<DimCategoryResponse> listCategories(Pageable pageable) {
        return ResponseNames.fillPage(categoryRepository.findAll(pageable).map(DimCategoryResponse::from));
    }

    public Optional<DimCategoryResponse> getCategory(Long id) {
        return ResponseNames.fillOptional(categoryRepository.findById(id).map(DimCategoryResponse::from));
    }

    @Transactional
    public DimCategoryResponse createCategory(DimCategoryRequest request) {
        DimCategory entity = new DimCategory();
        entity.setCategoryName(request.getCategoryName().trim());
        entity.setCategoryLevel(request.getCategoryLevel());
        entity.setParentCategoryId(request.getParentCategoryId());

        if (!"대".equals(entity.getCategoryLevel()) && !"중".equals(entity.getCategoryLevel())) {
            throw BusinessRuleException.badRequest("새 카테고리는 대분류 또는 중분류만 등록할 수 있습니다.");
        }
        if ("대".equals(entity.getCategoryLevel())) {
            entity.setParentCategoryId(null);
        } else {
            validateMiddleCategoryParent(entity.getParentCategoryId(), null);
        }
        nameUniqueness.check(DimCategory.class, "categoryName", entity.getCategoryName(), "categoryId", null,
                "parentCategoryId", entity.getParentCategoryId(), "카테고리(같은 상위)");

        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return ResponseNames.fillOne(DimCategoryResponse.from(categoryRepository.save(entity)));
    }

    @Transactional
    public DimCategoryResponse updateCategory(Long id, DimCategoryRequest request) {
        DimCategory existing = categoryRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("카테고리를 찾을 수 없습니다."));

        String level = request.getCategoryLevel();
        if ("대".equals(level)) {
            if (!"대".equals(existing.getCategoryLevel()) && categoryRepository.existsByParentCategoryId(id)) {
                throw BusinessRuleException.badRequest("하위 카테고리가 있는 항목은 대분류로 변경할 수 없습니다.");
            }
            existing.setParentCategoryId(null);
        } else if ("중".equals(level)) {
            if (!"중".equals(existing.getCategoryLevel()) && categoryRepository.existsByParentCategoryId(id)) {
                throw BusinessRuleException.badRequest("하위 카테고리가 있는 항목은 중분류로 변경할 수 없습니다.");
            }
            validateMiddleCategoryParent(request.getParentCategoryId(), id);
            existing.setParentCategoryId(request.getParentCategoryId());
        } else if (!("소".equals(level) && "소".equals(existing.getCategoryLevel()))) {
            throw BusinessRuleException.badRequest("카테고리 단계는 대분류 또는 중분류만 사용할 수 있습니다.");
        } else {
            if (request.getParentCategoryId() == null || !categoryRepository.existsById(request.getParentCategoryId())) {
                throw BusinessRuleException.badRequest("상위 카테고리를 찾을 수 없습니다.");
            }
            existing.setParentCategoryId(request.getParentCategoryId());
        }
        nameUniqueness.check(DimCategory.class, "categoryName", request.getCategoryName(), "categoryId", id,
                "parentCategoryId", existing.getParentCategoryId(), "카테고리(같은 상위)");

        existing.setCategoryName(request.getCategoryName().trim());
        existing.setCategoryLevel(level);
        existing.setUpdatedAt(LocalDateTime.now());
        return ResponseNames.fillOne(DimCategoryResponse.from(categoryRepository.save(existing)));
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw BusinessRuleException.notFound("카테고리를 찾을 수 없습니다.");
        }
        if (categoryRepository.existsByParentCategoryId(id)) {
            throw BusinessRuleException.badRequest("하위 카테고리가 있어 삭제할 수 없습니다.");
        }
        categoryRepository.deleteById(id);
    }

    private void validateMiddleCategoryParent(Long parentCategoryId, Long currentCategoryId) {
        if (parentCategoryId == null) {
            throw BusinessRuleException.badRequest("상위 대분류를 선택해 주세요.");
        }
        if (parentCategoryId.equals(currentCategoryId)) {
            throw BusinessRuleException.badRequest("자기 자신을 상위 카테고리로 지정할 수 없습니다.");
        }
        DimCategory parent = categoryRepository.findById(parentCategoryId).orElse(null);
        if (parent == null || !"대".equals(parent.getCategoryLevel())) {
            throw BusinessRuleException.badRequest("상위 카테고리는 등록된 대분류여야 합니다.");
        }
    }

    public Page<DimSeasonResponse> listSeasons(Pageable pageable) {
        return seasonRepository.findAll(pageable).map(DimSeasonResponse::from);
    }

    public Optional<DimSeasonResponse> getSeason(String id) {
        return seasonRepository.findById(id).map(DimSeasonResponse::from);
    }

    @Transactional
    public DimSeasonResponse createSeason(DimSeasonRequest request) {
        String half = request.getHalf().trim().toUpperCase(Locale.ROOT);
        String seasonId = String.format(Locale.ROOT, "%02d%s", Math.floorMod(request.getYear(), 100), half);
        if (seasonRepository.existsById(seasonId)) {
            throw BusinessRuleException.badRequest("이미 등록된 시즌입니다: " + seasonId);
        }

        LocalDateTime now = LocalDateTime.now();
        DimSeason entity = new DimSeason();
        entity.setSeasonId(seasonId);
        entity.setSeasonName(request.getSeasonName() == null || request.getSeasonName().isBlank()
                ? seasonId : request.getSeasonName().trim());
        entity.setYear(request.getYear());
        entity.setHalf(half);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return DimSeasonResponse.from(seasonRepository.save(entity));
    }

    @Transactional
    public DimSeasonResponse updateSeason(String id, DimSeasonRequest request) {
        DimSeason existing = seasonRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("시즌을 찾을 수 없습니다."));
        String requestedHalf = request.getHalf().trim().toUpperCase(Locale.ROOT);
        boolean semanticId = id.matches("^[0-9]{2}(SS|FW)$");
        if (semanticId && (!Objects.equals(existing.getYear(), request.getYear())
                || !Objects.equals(existing.getHalf(), requestedHalf))) {
            throw BusinessRuleException.badRequest("신규 시즌 코드의 연도와 구분은 ID에 포함되므로 수정할 수 없습니다.");
        }

        existing.setSeasonId(id);
        if (request.getSeasonName() != null && !request.getSeasonName().isBlank()) {
            existing.setSeasonName(request.getSeasonName().trim());
        }
        existing.setYear(request.getYear());
        existing.setHalf(requestedHalf);
        existing.setUpdatedAt(LocalDateTime.now());
        return DimSeasonResponse.from(seasonRepository.save(existing));
    }

    @Transactional
    public void deleteSeason(String id) {
        if (!seasonRepository.existsById(id)) {
            throw BusinessRuleException.notFound("시즌을 찾을 수 없습니다.");
        }
        seasonRepository.deleteById(id);
    }

    public Page<DimProductColorResponse> listColors(Pageable pageable) {
        return colorRepository.findAll(pageable).map(DimProductColorResponse::from);
    }

    public Optional<DimProductColorResponse> getColor(Long id) {
        return colorRepository.findById(id).map(DimProductColorResponse::from);
    }

    @Transactional
    public DimProductColorResponse createColor(DimProductColorRequest request) {
        DimProductColor entity = new DimProductColor();
        entity.setColorName(request.getColorName().trim());
        entity.setColorCode(request.getColorCode());
        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return DimProductColorResponse.from(colorRepository.save(entity));
    }

    @Transactional
    public DimProductColorResponse updateColor(Long id, DimProductColorRequest request) {
        DimProductColor existing = colorRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("상품 컬러를 찾을 수 없습니다."));
        existing.setColorName(request.getColorName().trim());
        existing.setColorCode(request.getColorCode());
        existing.setUpdatedAt(LocalDateTime.now());
        return DimProductColorResponse.from(colorRepository.save(existing));
    }

    @Transactional
    public void deleteColor(Long id) {
        if (!colorRepository.existsById(id)) {
            throw BusinessRuleException.notFound("상품 컬러를 찾을 수 없습니다.");
        }
        colorRepository.deleteById(id);
    }

    public Page<DimProductSizeResponse> listSizes(Pageable pageable) {
        return sizeRepository.findAll(pageable).map(DimProductSizeResponse::from);
    }

    public Optional<DimProductSizeResponse> getSize(String id) {
        return sizeRepository.findById(id).map(DimProductSizeResponse::from);
    }

    @Transactional
    public DimProductSizeResponse createSize(DimProductSizeRequest request) {
        String normalizedName = normalizeSizeName(request.getSizeName());
        String sizeId = "SZ_" + sizeTypeCode(request.getSizeType()) + "_" + normalizedName;
        if (sizeRepository.existsById(sizeId)) {
            throw BusinessRuleException.badRequest("같은 유형과 사이즈의 코드가 이미 존재합니다: " + sizeId);
        }

        LocalDateTime now = LocalDateTime.now();
        DimProductSize entity = new DimProductSize();
        entity.setSizeId(sizeId);
        entity.setSizeName(request.getSizeName().trim());
        entity.setSizeType(request.getSizeType());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return DimProductSizeResponse.from(sizeRepository.save(entity));
    }

    @Transactional
    public void deleteSize(String id) {
        if (!sizeRepository.existsById(id)) {
            throw BusinessRuleException.notFound("상품 사이즈를 찾을 수 없습니다.");
        }
        sizeRepository.deleteById(id);
    }

    private String normalizeSizeName(String value) {
        String normalized = value.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", "_");
        if (!normalized.matches("[A-Z0-9_]+")) {
            throw BusinessRuleException.badRequest("사이즈명은 영문, 숫자, 밑줄만 사용할 수 있습니다.");
        }
        return normalized;
    }

    private String sizeTypeCode(String sizeType) {
        return switch (sizeType) {
            case "의류" -> "A";
            case "신발" -> "S";
            case "기타" -> "O";
            default -> throw BusinessRuleException.badRequest("지원하지 않는 사이즈 유형입니다.");
        };
    }
}
