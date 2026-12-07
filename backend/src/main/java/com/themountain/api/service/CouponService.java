package com.themountain.api.service;

import com.themountain.api.entity.DimCoupon;
import com.themountain.api.entity.FactCouponUsage;
import com.themountain.api.entity.FactCustomerCoupon;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimCouponRepository;
import com.themountain.api.repository.FactCouponUsageRepository;
import com.themountain.api.repository.FactCustomerCouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.HashMap;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CouponService {

    private final FactCustomerCouponRepository customerCouponRepo;
    private final DimCouponRepository couponRepo;
    private final FactCouponUsageRepository couponUsageRepo;

    /** 내 쿠폰 전체 목록 (사용완료 + 만료 포함) */
    public List<Map<String, Object>> getAvailableCoupons(String customerId) {
        LocalDate today = LocalDate.now();
        List<FactCustomerCoupon> owned = customerCouponRepo.findByCustomerId(customerId);
        Map<Long, DimCoupon> couponsById = couponRepo.findAllById(
                        owned.stream().map(FactCustomerCoupon::getCouponId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(DimCoupon::getCouponId, Function.identity()));
        return owned.stream()
                .map(cc -> {
                    DimCoupon coupon = couponsById.get(cc.getCouponId());
                    if (coupon == null) return null;
                    boolean expired = coupon.getValidTo().isBefore(today);
                    boolean used = "Y".equals(cc.getUsed());
                    Map<String, Object> map = new HashMap<>();
                    map.put("customerCouponId", cc.getCustomerCouponId());
                    map.put("couponId", coupon.getCouponId());
                    map.put("couponName", coupon.getCouponName());
                    map.put("discountValue", coupon.getDiscountValue());
                    map.put("validTo", coupon.getValidTo().toString());
                    map.put("used", cc.getUsed());
                    map.put("usedAt", cc.getUpdatedAt() != null && used ? cc.getUpdatedAt().toString() : null);
                    map.put("expired", expired);
                    return map;
                })
                .filter(m -> m != null)
                .collect(Collectors.toList());
    }

    /** 쿠폰 유효성 검증 후 할인 금액 반환 */
    public BigDecimal validateCoupon(String customerId, Long couponId) {
        FactCustomerCoupon cc = customerCouponRepo.findByCustomerIdAndCouponId(customerId, couponId)
                .orElseThrow(() -> BusinessRuleException.notFound("보유하지 않은 쿠폰입니다."));
        return checkUsable(cc, couponId).getDiscountValue();
    }

    /**
     * 쿠폰 사용 처리. 보유 쿠폰 행을 잠근 뒤 사용 여부를 다시 확인해
     * 같은 쿠폰이 동시에 두 주문에 쓰이지 않게 한다.
     */
    @Transactional
    public void useCoupon(String customerId, Long couponId, String orderId) {
        FactCustomerCoupon cc = customerCouponRepo.findByCustomerIdAndCouponIdForUpdate(customerId, couponId)
                .orElseThrow(() -> BusinessRuleException.notFound("보유하지 않은 쿠폰입니다."));
        DimCoupon coupon = checkUsable(cc, couponId);

        cc.setUsed("Y");
        customerCouponRepo.save(cc);

        // dim_coupon used_count 증가
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepo.save(coupon);

        // 사용 내역 기록
        FactCouponUsage usage = new FactCouponUsage();
        usage.setCouponId(couponId);
        usage.setCustomerId(customerId);
        usage.setOrderId(orderId);
        usage.setUsedDate(LocalDate.now());
        couponUsageRepo.save(usage);
        log.info("[Coupon] 사용 customerId={} couponId={} orderId={} discount={}",
                customerId, couponId, orderId, coupon.getDiscountValue());
    }

    private DimCoupon checkUsable(FactCustomerCoupon cc, Long couponId) {
        if ("Y".equals(cc.getUsed())) {
            throw BusinessRuleException.badRequest("이미 사용된 쿠폰입니다.");
        }
        DimCoupon coupon = couponRepo.findById(couponId)
                .orElseThrow(() -> BusinessRuleException.notFound("쿠폰 정보를 찾을 수 없습니다."));
        if (coupon.getValidFrom() != null && coupon.getValidFrom().isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("아직 사용할 수 없는 쿠폰입니다. (유효 시작일 " + coupon.getValidFrom() + ")");
        }
        if (coupon.getValidTo().isBefore(LocalDate.now())) {
            throw BusinessRuleException.badRequest("유효기간이 만료된 쿠폰입니다.");
        }
        return coupon;
    }
}
