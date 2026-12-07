package com.themountain.api.service;

import com.themountain.api.dto.cart.CartAddRequest;
import com.themountain.api.dto.cart.CartItemResponse;
import com.themountain.api.dto.cart.CartMergeRequest;
import com.themountain.api.entity.FactCart;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.FactCartRepository;
import com.themountain.api.service.support.MasterNames;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartService {

    private static final String STATUS_IN_CART = "담김";
    private static final String STATUS_DELETED = "삭제";

    private final FactCartRepository cartRepository;
    private final DimProductRepository productRepository;
    private final CartPricingService cartPricingService;
    private final MasterNames masterNames;

    /**
     * 장바구니 조회.
     *
     * SKU ID로 상품 마스터를 조회하고
     * 정상 판매가격 및 프로모션을 적용한 가격을 반환한다.
     */
    @Transactional(readOnly = true)
    public List<CartItemResponse> getCartItems(
            String customerId,
            String guestId
    ) {
        List<FactCart> items;

        if (customerId != null && !customerId.isBlank()) {
            items = cartRepository.findByCustomerIdAndStatus(
                    customerId,
                    STATUS_IN_CART
            );
        } else if (guestId != null && !guestId.isBlank()) {
            items = cartRepository.findByGuestIdAndStatus(
                    guestId,
                    STATUS_IN_CART
            );
        } else {
            items = List.of();
        }

        List<CartItemResponse> responses = items.stream()
                .map(this::toResponseWithCurrentPrice)
                .collect(Collectors.toList());
        fillBrandNames(responses);
        fillStatusCodes(responses);
        return responses;
    }

    /** 화면이 품절·단종 상품을 표시할 수 있게 SKU의 판매 상태를 한 번에 묶어 채운다. */
    private void fillStatusCodes(List<CartItemResponse> responses) {
        if (responses.isEmpty()) return;
        Map<String, String> statuses = productRepository.findAllById(
                        responses.stream().map(CartItemResponse::getProductId).collect(Collectors.toSet()))
                .stream()
                .filter(p -> p.getStatusCode() != null)
                .collect(Collectors.toMap(DimProduct::getProductId, DimProduct::getStatusCode));
        responses.forEach(r -> r.setStatusCode(statuses.get(r.getProductId())));
    }

    /** 화면에 상품명 위 브랜드를 보여 주기 위해 상품의 현재 브랜드 이름을 한 번에 묶어 채운다(조회 실패는 빈 이름). */
    private void fillBrandNames(List<CartItemResponse> responses) {
        if (responses.isEmpty()) return;
        Map<String, String> brandNames = masterNames.productBrandNames(
                responses.stream().map(CartItemResponse::getProductId).collect(Collectors.toSet()));
        responses.forEach(r -> r.setBrandName(brandNames.get(r.getProductId())));
    }

    private CartItemResponse withBrandName(CartItemResponse response) {
        fillBrandNames(List.of(response));
        return response;
    }

    /**
     * 장바구니 담기.
     * 요청 body의 가격은 사용하지 않는다.
     */
    @Transactional
    public CartItemResponse addItem(CartAddRequest req) {

        if (req == null) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "장바구니 요청 정보가 없습니다."
            );
        }

        if (req.getQty() < 1) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "상품 수량은 1개 이상이어야 합니다."
            );
        }

        CartPriceInfo priceInfo =
                cartPricingService.findCurrentPriceInfoForSku(req.getProductId());

        if (priceInfo.finalPrice == null) {
            throw new BusinessRuleException(
                    HttpStatus.CONFLICT,
                    "현재 판매 가격이 등록되지 않았습니다. 가격 준비중입니다."
            );
        }

        Optional<FactCart> existingOpt = findExisting(req);

        if (existingOpt.isPresent()) {
            FactCart existing = existingOpt.get();

            existing.setQty(existing.getQty() + req.getQty());
            existing.setUpdatedAt(LocalDateTime.now());

            FactCart saved = cartRepository.save(existing);

            return withBrandName(toResponseWithPrice(saved, priceInfo));
        }

        FactCart cart = new FactCart();

        cart.setCustomerId(req.getCustomerId());
        cart.setGuestId(req.getGuestId());
        cart.setProductId(req.getProductId());
        cart.setProductName(req.getProductName());
        cart.setProductImage(req.getProductImage());

        // 가격은 fact_cart에 저장하지 않는다.
        cart.setColor(req.getColor());
        cart.setSize(req.getSize());
        cart.setQty(req.getQty());
        cart.setStatus(STATUS_IN_CART);

        LocalDateTime now = LocalDateTime.now();

        cart.setAddedAt(now);
        cart.setCreatedAt(now);
        cart.setUpdatedAt(now);

        FactCart saved = cartRepository.save(cart);

        return withBrandName(toResponseWithPrice(saved, priceInfo));
    }

    /**
     * 장바구니 수량 변경.
     * 수량 변경 시점의 최종 판매가격을 다시 계산한다.
     */
    @Transactional
    public CartItemResponse updateQty(Long cartId, int qty) {

        if (qty < 1) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "상품 수량은 1개 이상이어야 합니다."
            );
        }

        FactCart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "장바구니 항목을 찾을 수 없습니다."
                ));

        if (!STATUS_IN_CART.equals(cart.getStatus())) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "현재 장바구니에 담긴 상품만 수정할 수 있습니다."
            );
        }

        cart.setQty(qty);
        cart.setUpdatedAt(LocalDateTime.now());

        FactCart saved = cartRepository.save(cart);

        return withBrandName(toResponseWithCurrentPrice(saved));
    }

    /**
     * 장바구니 상품 삭제.
     */
    @Transactional
    public void removeItem(Long cartId) {

        FactCart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "장바구니 항목을 찾을 수 없습니다."
                ));

        cart.setStatus(STATUS_DELETED);
        cart.setUpdatedAt(LocalDateTime.now());

        cartRepository.save(cart);
    }

    /**
     * 비회원 장바구니 회원 장바구니로 병합.
     */
    @Transactional
    public void mergeGuestCart(CartMergeRequest req) {

        cartRepository.mergeGuestCart(
                req.getCustomerId(),
                req.getGuestId()
        );
    }

    /**
     * 현재 가격 정보로 장바구니 응답 생성.
     */
    private CartItemResponse toResponseWithCurrentPrice(
            FactCart cart
    ) {

        CartPriceInfo priceInfo =
                cartPricingService.findCurrentPriceInfoForSku(cart.getProductId());

        return toResponseWithPrice(cart, priceInfo);
    }

    /**
     * 장바구니 응답 DTO 생성.
     */
    private CartItemResponse toResponseWithPrice(
            FactCart cart,
            CartPriceInfo priceInfo
    ) {

        CartItemResponse response = new CartItemResponse();

        response.setCartId(cart.getCartId());
        response.setProductId(cart.getProductId());
        response.setProductName(cart.getProductName());
        response.setProductImage(cart.getProductImage());

        // 최종 판매가격
        response.setPrice(
                priceInfo.finalPrice == null
                        ? null
                        : toWonInteger(priceInfo.finalPrice)
        );

        // 정상 판매가격
        response.setRegularPrice(
                priceInfo.regularPrice == null
                        ? null
                        : toWonInteger(priceInfo.regularPrice)
        );

        // 실제 적용 할인율
        response.setDiscountRate(priceInfo.discountRate);

        // 프로모션 이름
        response.setPromotionName(priceInfo.promotionName);

        response.setColor(cart.getColor());
        response.setSize(cart.getSize());
        response.setQty(cart.getQty());
        response.setStatus(cart.getStatus());
        response.setAddedAt(cart.getAddedAt());

        return response;
    }

    /**
     * 원 단위 정수 변환.
     */
    private Integer toWonInteger(BigDecimal price) {

        try {
            return price.intValueExact();

        } catch (ArithmeticException ex) {
            throw new IllegalStateException(
                    "상품 가격은 원 단위 정수여야 합니다.",
                    ex
            );
        }
    }

    /**
     * 동일 상품 및 옵션 장바구니 조회.
     */
    private Optional<FactCart> findExisting(CartAddRequest req) {

        if (req.getCustomerId() != null &&
                !req.getCustomerId().isBlank()) {

            return cartRepository
                    .findByCustomerIdAndProductIdAndColorAndSizeAndStatus(
                            req.getCustomerId(),
                            req.getProductId(),
                            req.getColor(),
                            req.getSize(),
                            STATUS_IN_CART
                    );

        } else if (req.getGuestId() != null &&
                !req.getGuestId().isBlank()) {

            return cartRepository
                    .findByGuestIdAndProductIdAndColorAndSizeAndStatus(
                            req.getGuestId(),
                            req.getProductId(),
                            req.getColor(),
                            req.getSize(),
                            STATUS_IN_CART
                    );
        }

        return Optional.empty();
    }

}
