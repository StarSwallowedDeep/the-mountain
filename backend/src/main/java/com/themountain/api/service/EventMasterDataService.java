package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.masterdata.DimCouponRequest;
import com.themountain.api.dto.masterdata.DimCouponResponse;
import com.themountain.api.dto.masterdata.DimEventRequest;
import com.themountain.api.dto.masterdata.DimEventResponse;
import com.themountain.api.entity.DimCoupon;
import com.themountain.api.entity.DimEvent;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimCouponRepository;
import com.themountain.api.repository.DimEventRepository;
import com.themountain.api.repository.DimPromotionRepository;
import com.themountain.api.repository.MartEventSalesRepository;
import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.PageDefaults;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.themountain.api.repository.DimCategoryRepository;
import com.themountain.api.service.support.NameUniqueness;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventMasterDataService {
    private final NameUniqueness nameUniqueness;
    private final DimCouponRepository dimCouponRepository;
    private final DimEventRepository dimEventRepository;
    private final ImageService imageService;
    private final MasterReferences refs;
    private final DimPromotionRepository dimPromotionRepository;
    private final DimCategoryRepository dimCategoryRepository;
    private final MartEventSalesRepository martEventSalesRepository;

    public Page<DimCouponResponse> listCoupons(Pageable pageable) {
        return MasterCrudSupport.page(dimCouponRepository, pageable, DimCouponResponse::from);
    }

    public Optional<DimCouponResponse> getCoupon(Long id) {
        return MasterCrudSupport.get(dimCouponRepository, id, DimCouponResponse::from);
    }

    @Transactional
    public DimCouponResponse createCoupon(DimCouponRequest request) {
        validateCoupon(request, null);
        return MasterCrudSupport.create(dimCouponRepository, request, DimCoupon::new, entity -> { }, DimCouponResponse::from);
    }

    @Transactional
    public Optional<DimCouponResponse> updateCoupon(Long id, DimCouponRequest request) {
        validateCoupon(request, id);
        // 이미 발급된 쿠폰의 금액·유효기간을 바꾸면 발급·사용 건의 할인이 소급 변경되므로 막는다(이름만 수정 가능).
        dimCouponRepository.findById(id).ifPresent(coupon -> {
            boolean changed = coupon.getDiscountValue().compareTo(request.getDiscountValue()) != 0
                    || !coupon.getValidFrom().equals(request.getValidFrom())
                    || !coupon.getValidTo().equals(request.getValidTo());
            if (changed && coupon.getIssueCount() != null && coupon.getIssueCount() > 0) {
                throw BusinessRuleException.badRequest("이미 발급된 쿠폰은 할인 금액과 유효기간을 바꿀 수 없습니다.");
            }
        });
        return MasterCrudSupport.update(dimCouponRepository, id, request, DimCoupon::new, DimCoupon::setCouponId, DimCouponResponse::from);
    }

    @Transactional
    public boolean deleteCoupon(Long id) {
        return MasterCrudSupport.delete(dimCouponRepository, id);
    }

    public Page<DimEventResponse> listEvents(Pageable pageable, boolean activeOnly) {
        // 쇼핑몰만 activeOnly=true 로 호출해 비활성 이벤트를 숨긴다(어드민은 전체 조회).
        Page<DimEvent> events = activeOnly
                ? dimEventRepository.findByIsActive("Y", PageDefaults.newestFirst(pageable, "eventId"))
                : dimEventRepository.findAll(pageable);
        return ResponseNames.fillPage(events.map(DimEventResponse::from));
    }

    public Optional<DimEventResponse> getEvent(Long id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimEventRepository, id, DimEventResponse::from));
    }

    @Transactional
    public DimEventResponse createEvent(DimEventRequest request) {
        validateEvent(request);
        return ResponseNames.fillOne(MasterCrudSupport.create(dimEventRepository, request, DimEvent::new, entity -> { }, DimEventResponse::from));
    }

    @Transactional
    public Optional<DimEventResponse> updateEvent(Long id, DimEventRequest request) {
        validateEvent(request);
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimEventRepository, id, request, DimEvent::new, DimEvent::setEventId, DimEventResponse::from));
    }

    private void validateCoupon(DimCouponRequest request, Long currentId) {
        nameUniqueness.check(DimCoupon.class, "couponName", request.getCouponName(), "couponId", currentId, "쿠폰");
        if (request.getDiscountValue().signum() <= 0) {
            throw BusinessRuleException.badRequest("할인 금액은 0보다 커야 합니다.");
        }
        if (request.getValidFrom().isAfter(request.getValidTo())) {
            throw BusinessRuleException.badRequest("유효 시작일은 유효 종료일보다 늦을 수 없습니다.");
        }
    }

    private void validateEvent(DimEventRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw BusinessRuleException.badRequest("시작일은 종료일보다 늦을 수 없습니다.");
        }
        refs.channel(request.getChannelId());
        if (request.getPromotionId() != null && !dimPromotionRepository.existsById(request.getPromotionId())) {
            throw BusinessRuleException.badRequest("존재하지 않는 프로모션입니다: " + request.getPromotionId());
        }
        if (request.getTargetCategoryId() != null && !dimCategoryRepository.existsById(request.getTargetCategoryId())) {
            throw BusinessRuleException.badRequest("존재하지 않는 카테고리입니다: " + request.getTargetCategoryId());
        }
    }

    @Transactional
    public boolean deleteEvent(Long id) {
        String imageUrl = dimEventRepository.findById(id).map(DimEvent::getImageUrl).orElse(null);
        boolean deleted = MasterCrudSupport.delete(dimEventRepository, id);
        if (deleted) {
            martEventSalesRepository.deleteByEventId(id);
            imageService.deleteImageFile(imageUrl);
        }
        return deleted;
    }

    /** 이벤트 이미지 파일을 /uploads/events/ 에 저장하고 기존 이미지를 교체한다. (JPG/PNG/WEBP) */
    @Transactional
    public DimEventResponse uploadEventImage(Long id, MultipartFile file) {
        if (file == null || file.isEmpty()) throw BusinessRuleException.badRequest("이미지 파일을 선택해 주세요.");
        String extension = imageService.allowedExtension(file.getContentType());
        if (extension == null) throw BusinessRuleException.badRequest("JPG, PNG, WEBP 이미지만 업로드할 수 있습니다.");
        DimEvent event = dimEventRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("이벤트를 찾을 수 없습니다."));

        String filename = "event_" + id + "_" + UUID.randomUUID().toString().replace("-", "") + extension;
        String previousImageUrl = event.getImageUrl();
        String imageUrl;
        try {
            imageUrl = imageService.saveFile("events", filename, file);
        } catch (IOException e) {
            throw new BusinessRuleException(HttpStatus.INTERNAL_SERVER_ERROR, "이미지 파일 저장에 실패했습니다.", e);
        }

        event.setImageUrl(imageUrl);
        DimEvent saved = dimEventRepository.save(event);
        if (previousImageUrl != null && !previousImageUrl.equals(imageUrl)) imageService.deleteImageFile(previousImageUrl);
        return ResponseNames.fillOne(DimEventResponse.from(saved));
    }

    @Transactional
    public DimEventResponse deleteEventImage(Long id) {
        DimEvent event = dimEventRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("이벤트를 찾을 수 없습니다."));
        imageService.deleteImageFile(event.getImageUrl());
        event.setImageUrl(null);
        return ResponseNames.fillOne(DimEventResponse.from(dimEventRepository.save(event)));
    }
}
