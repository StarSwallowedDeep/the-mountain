package com.themountain.api.service;

import com.themountain.api.entity.HistProductPrice;
import com.themountain.api.repository.DimPricePolicyRepository;
import com.themountain.api.repository.HistProductPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.entity.DimPromotionProduct;
import com.themountain.api.repository.DimPromotionProductRepository;
import com.themountain.api.repository.DimPromotionRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductMasterPriceService {

    private static final ZoneId BUSINESS_TIME_ZONE =
            ZoneId.of("Asia/Seoul");

    private final HistProductPriceRepository priceRepository;
    private final DimPricePolicyRepository pricePolicyRepository;
    private final DimPromotionProductRepository promotionProductRepository;
    private final DimPromotionRepository promotionRepository;

    /**
     * 상품 마스터 ID 기준 현재 적용 가격 조회
     */
    public Optional<BigDecimal> findCurrentPriceByMasterProductId(
            String masterProductId
    ) {
        return findPriceOn(masterProductId, LocalDate.now(BUSINESS_TIME_ZONE));
    }

    /**
     * 상품 마스터 ID 기준 지정한 날짜에 적용되는 가격 조회
     */
    public Optional<BigDecimal> findPriceOn(
            String masterProductId,
            LocalDate today
    ) {
        if (masterProductId == null || masterProductId.isBlank()) {
            return Optional.empty();
        }

        return priceRepository.findByProductId(masterProductId).stream()
                .filter(price -> price.getPrice() != null)
                .filter(price -> price.getPrice().signum() > 0)
                .filter(price -> price.getEffectiveFrom() != null)
                .filter(price -> !price.getEffectiveFrom().isAfter(today))
                .filter(price ->
                        price.getEffectiveTo() == null
                                || !price.getEffectiveTo().isBefore(today)
                )
                .max(Comparator.comparing(
                        HistProductPrice::getEffectiveFrom
                ).thenComparing(
                        HistProductPrice::getPriceHistId
                ))
                .map(HistProductPrice::getPrice);
    }

    /**
     * 신규 상품 가격 등록
     *
     * 새 가격 시작일과 기존 가격 기간이 겹치면
     * 기존 가격 종료일을 새 시작일의 전날로 조정한다.
     */
    @Transactional
    public HistProductPrice createPrice(HistProductPrice request) {

        validatePrice(request);

        String productId = request.getProductId();
        LocalDate newStart = request.getEffectiveFrom();
        LocalDate newEnd = request.getEffectiveTo();

        List<HistProductPrice> histories =
                priceRepository.findAllByProductIdForUpdate(productId);

        // 동일한 시작일 중복 등록 방지
        boolean duplicateStart = histories.stream()
                .anyMatch(history ->
                        history.getEffectiveFrom().equals(newStart)
                );

        if (duplicateStart) {
            throw new IllegalStateException(
                    "동일한 적용 시작일에 등록된 가격이 있습니다. 기존 가격을 수정해주세요."
            );
        }

        // 신규 가격보다 먼저 시작한 가격의 종료일 조정
        LocalDate previousDay = newStart.minusDays(1);

        for (HistProductPrice history : histories) {

            boolean startsBefore =
                    history.getEffectiveFrom().isBefore(newStart);

            LocalDate oldEnd = history.getEffectiveTo();

            boolean overlapsNewStart =
                    oldEnd == null || !oldEnd.isBefore(newStart);

            if (startsBefore && overlapsNewStart) {

                history.setEffectiveTo(previousDay);
                history.setUpdatedAt(
                        LocalDateTime.now(BUSINESS_TIME_ZONE)
                );

                priceRepository.save(history);
            }
        }

        // 신규 가격 뒤에 예약된 가장 가까운 가격 확인
        LocalDate nextStart = histories.stream()
                .map(HistProductPrice::getEffectiveFrom)
                .filter(date -> date.isAfter(newStart))
                .min(LocalDate::compareTo)
                .orElse(null);

        // 미래 가격과 겹치지 않도록 신규 종료일 조정
        if (nextStart != null) {

            LocalDate maximumEnd = nextStart.minusDays(1);

            if (newEnd == null || newEnd.isAfter(maximumEnd)) {
                newEnd = maximumEnd;
            }
        }

        if (newEnd != null && newEnd.isBefore(newStart)) {
            throw new IllegalStateException(
                    "가격 적용 기간이 올바르지 않습니다."
            );
        }

        request.setPriceHistId(null);
        request.setEffectiveTo(newEnd);

        LocalDateTime now =
                LocalDateTime.now(BUSINESS_TIME_ZONE);

        request.setCreatedAt(now);
        request.setUpdatedAt(now);

        HistProductPrice saved = priceRepository.save(request);
        priceRepository.flush();
        checkPromotionPrices(saved.getProductId());
        return saved;
    }

    /**
     * 가격 이력 종료일 수정
     */
    @Transactional
    public HistProductPrice updateEffectiveTo(
            Long priceHistId,
            LocalDate effectiveTo
    ) {

        HistProductPrice existing = priceRepository.findById(priceHistId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "가격 이력을 찾을 수 없습니다."
                ));

        List<HistProductPrice> histories =
                priceRepository.findAllByProductIdForUpdate(
                        existing.getProductId()
                );

        HistProductPrice target = histories.stream()
                .filter(item ->
                        item.getPriceHistId().equals(priceHistId)
                )
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "가격 이력을 찾을 수 없습니다."
                ));

        LocalDate startDate = target.getEffectiveFrom();

        if (effectiveTo != null && effectiveTo.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "종료일은 시작일보다 빠를 수 없습니다."
            );
        }

        LocalDate nextStart = histories.stream()
                .map(HistProductPrice::getEffectiveFrom)
                .filter(date -> date.isAfter(startDate))
                .min(LocalDate::compareTo)
                .orElse(null);

        if (nextStart != null) {

            if (effectiveTo == null ||
                    !effectiveTo.isBefore(nextStart)) {

                throw new IllegalStateException(
                        "다음 가격의 시작일과 중복됩니다. 종료일은 "
                                + nextStart.minusDays(1)
                                + "까지 설정할 수 있습니다."
                );
            }
        }

        target.setEffectiveTo(effectiveTo);
        target.setUpdatedAt(
                LocalDateTime.now(BUSINESS_TIME_ZONE)
        );

        HistProductPrice saved = priceRepository.save(target);
        priceRepository.flush();
        checkPromotionPrices(saved.getProductId());
        return saved;
    }

    /**
     * 가격 이력 삭제
     */
    @Transactional
    public void deletePrice(Long priceHistId) {

        HistProductPrice existing = priceRepository.findById(priceHistId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "가격 이력을 찾을 수 없습니다."
                ));

        priceRepository.findAllByProductIdForUpdate(
                existing.getProductId()
        );

        priceRepository.delete(existing);
        priceRepository.flush();
        checkPromotionPrices(existing.getProductId());
    }

    /**
     * 끝나지 않은 프로모션에 들어 있는 상품은 정상가가 사라지거나, 고정 행사가가 정상가 이상이 되도록 바꿀 수 없다.
     * 가격을 저장·삭제한 직후 호출하며, 위반이면 예외로 트랜잭션을 되돌린다.
     */
    private void checkPromotionPrices(String masterProductId) {
        LocalDate today = LocalDate.now(BUSINESS_TIME_ZONE);
        Optional<BigDecimal> current = findCurrentPriceByMasterProductId(masterProductId);
        for (DimPromotionProduct row : promotionProductRepository.findByMasterProductId(masterProductId)) {
            boolean ended = promotionRepository.findById(row.getPromotionId())
                    .map(promotion -> promotion.getEndDate() != null && promotion.getEndDate().isBefore(today))
                    .orElse(true);
            if (ended) continue;
            if (current.isEmpty()) {
                throw BusinessRuleException.badRequest(
                        "끝나지 않은 프로모션에 등록된 상품이라 현재 적용되는 정상가를 없앨 수 없습니다. 프로모션에서 상품을 먼저 제외해 주세요.");
            }
            if (row.getSalePrice() != null && row.getSalePrice().compareTo(current.get()) >= 0) {
                throw BusinessRuleException.badRequest(
                        "프로모션의 고정 행사가(" + row.getSalePrice().stripTrailingZeros().toPlainString()
                                + "원)가 정상가(" + current.get().stripTrailingZeros().toPlainString()
                                + "원) 이상이 됩니다. 프로모션 상품의 행사가를 먼저 조정해 주세요.");
            }
        }
    }

    /**
     * 가격 등록 유효성 검사
     */
    private void validatePrice(HistProductPrice request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "가격 등록 정보가 없습니다."
            );
        }

        if (request.getProductId() == null ||
                request.getProductId().isBlank()) {
            throw new IllegalArgumentException(
                    "상품 마스터 ID가 필요합니다."
            );
        }

        if (request.getPolicyId() == null) {
            throw new IllegalArgumentException(
                    "가격 정책 ID가 필요합니다."
            );
        }

        if (!pricePolicyRepository.existsById(request.getPolicyId())) {
            throw new IllegalArgumentException(
                    "선택한 가격 정책을 찾을 수 없습니다."
            );
        }

        if (request.getPrice() == null ||
                request.getPrice().signum() <= 0) {
            throw new IllegalArgumentException(
                    "판매가격은 0보다 커야 합니다."
            );
        }

        if (request.getEffectiveFrom() == null) {
            throw new IllegalArgumentException(
                    "가격 적용 시작일이 필요합니다."
            );
        }

        if (request.getEffectiveTo() != null &&
                request.getEffectiveTo().isBefore(
                        request.getEffectiveFrom()
                )) {
            throw new IllegalArgumentException(
                    "종료일은 시작일보다 빠를 수 없습니다."
            );
        }
    }
}
