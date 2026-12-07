package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.service.support.MasterCrudSupport;

import com.themountain.api.dto.inquiry.InquiryRequest;
import com.themountain.api.dto.crm.AdminFactCsInquiryResponse;
import com.themountain.api.dto.crm.FactCsInquiryResponse;
import com.themountain.api.dto.inquiry.InquiryResponse;
import com.themountain.api.entity.FactCsInquiry;
import com.themountain.api.entity.FactCustomerActivity;
import com.themountain.api.repository.FactCsInquiryRepository;
import com.themountain.api.repository.FactCustomerActivityRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CsInquiryService {

    private final FactCsInquiryRepository inquiryRepository;
    private final FactCustomerActivityRepository activityRepository;
    private final FactSalesOrderItemRepository orderItemRepository;

    @Transactional(readOnly = true)
    public Page<FactCsInquiryResponse> listAllInquiries(Pageable pageable) {
        return inquiryRepository.findAll(pageable).map(FactCsInquiryResponse::from);
    }

    @Transactional(readOnly = true)
    public Optional<FactCsInquiryResponse> getInquiry(Long id) {
        return inquiryRepository.findById(id).map(FactCsInquiryResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<AdminFactCsInquiryResponse> listAdminInquiries(Pageable pageable) {
        return inquiryRepository.findAll(pageable).map(AdminFactCsInquiryResponse::from);
    }

    @Transactional
    public Optional<AdminFactCsInquiryResponse> replyAdminInquiry(Long inquiryId, String reply) {
        FactCsInquiry inquiry = inquiryRepository.findById(inquiryId).orElse(null);
        if (inquiry == null) return Optional.empty();
        LocalDateTime now = LocalDateTime.now();
        inquiry.setReply(reply);
        inquiry.setRepliedAt(now);
        inquiry.setStatus("완료");
        inquiry.setUpdatedAt(now);
        return Optional.of(AdminFactCsInquiryResponse.from(inquiryRepository.save(inquiry)));
    }

    @Transactional
    public boolean deleteAdminInquiry(Long inquiryId) {
        return MasterCrudSupport.delete(inquiryRepository, inquiryId);
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> getMyInquiries(String customerId) {
        return inquiryRepository.findByCustomerIdOrderByCreatedDateDesc(customerId)
                .stream().map(InquiryResponse::from).collect(Collectors.toList());
    }

    @Transactional
    public InquiryResponse createInquiry(String customerId, InquiryRequest req) {
        validateOwnOrderItem(customerId, req.getOrderItemId());
        FactCsInquiry inquiry = new FactCsInquiry();
        inquiry.setCustomerId(customerId);
        inquiry.setInquiryType(req.getInquiryType());
        inquiry.setTitle(req.getTitle());
        inquiry.setContent(req.getContent());
        inquiry.setOrderItemId(req.getOrderItemId());
        inquiry.setStatus("접수");
        inquiry.setCreatedDate(LocalDate.now());
        inquiry.setCreatedAt(LocalDateTime.now());
        inquiry.setUpdatedAt(LocalDateTime.now());
        InquiryResponse result = InquiryResponse.from(inquiryRepository.save(inquiry));

        // 고객 활동 기록
        FactCustomerActivity activity = new FactCustomerActivity();
        activity.setCustomerId(customerId);
        activity.setActivityType("문의");
        activity.setActivityDate(LocalDateTime.now());
        activity.setCreatedAt(LocalDateTime.now());
        activity.setUpdatedAt(LocalDateTime.now());
        activityRepository.save(activity);

        return result;
    }

    // 상품 문의의 주문 품목은 본인 주문의 품목만 허용한다. 일반 문의는 품목이 없어 건너뛴다.
    // 없는 품목과 남의 품목을 구분해 알려 주지 않는다(주문 번호 탐색 방지).
    private void validateOwnOrderItem(String customerId, Long orderItemId) {
        if (orderItemId == null) return;
        if (!orderItemRepository.existsByOrderItemSeqAndCustomerId(orderItemId, customerId)) {
            throw BusinessRuleException.badRequest("본인의 주문 상품만 선택할 수 있습니다.");
        }
    }

    @Transactional
    public void deleteInquiry(String customerId, Long inquiryId) {
        FactCsInquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() -> BusinessRuleException.notFound("문의를 찾을 수 없습니다."));
        if (!inquiry.getCustomerId().equals(customerId)) {
            throw BusinessRuleException.badRequest("본인의 문의만 삭제할 수 있습니다.");
        }
        if ("완료".equals(inquiry.getStatus())) {
            throw BusinessRuleException.badRequest("답변이 완료된 문의는 삭제할 수 없습니다.");
        }
        inquiryRepository.delete(inquiry);
    }
}
