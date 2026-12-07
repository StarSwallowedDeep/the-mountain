package com.themountain.api.service.support;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * 응답 DTO의 ID 필드 옆 이름 필드(orgId → orgName 등)를 채운다.
 * 이름은 {@link MasterNames}가 ID를 모아 한 번에 조회하므로 행마다 조회하지 않는다.
 * DTO에 해당 이름 필드(String, setter)가 있고 값이 비어 있을 때만 채운다. 이미 이름이 있으면 건드리지 않는다.
 * 고객(customerId)은 개인정보라 다루지 않는다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResponseNames {

    // whenProp/whenValue: 비어 있지 않으면 그 속성 값이 whenValue 와 같은 행에만 이름을 채운다(예: locationType 이 '창고'일 때만).
    private record Rule(String idProp, String nameProp, Function<Set<String>, Map<String, String>> loader,
                        String whenProp, String whenValue) {
        Rule(String idProp, String nameProp, Function<Set<String>, Map<String, String>> loader) {
            this(idProp, nameProp, loader, null, null);
        }
    }

    // 공통 부모 서비스(AbstractJpaDto*Service)처럼 스프링 주입을 받을 수 없는 곳에서 쓰기 위한 정적 참조
    private static volatile ResponseNames instance;

    private final MasterNames names;

    private List<Rule> rules;

    @jakarta.annotation.PostConstruct
    void register() {
        instance = this;
    }

    /** 주입 없이 쓰는 호출부용. 빈이 아직 없으면 입력을 그대로 돌려준다. */
    public static <R> Page<R> fillPage(Page<R> page) {
        ResponseNames self = instance;
        return self == null ? page : self.pageOf(page);
    }

    public static <R> Optional<R> fillOptional(Optional<R> value) {
        ResponseNames self = instance;
        return self == null ? value : self.optionalOf(value);
    }

    public static <R> R fillOne(R bean) {
        ResponseNames self = instance;
        return self == null ? bean : self.oneOf(bean);
    }

    public static <R> List<R> fillList(List<R> list) {
        ResponseNames self = instance;
        return self == null ? list : self.listOf(list);
    }

    public <R> Page<R> pageOf(Page<R> page) {
        fillAll(page.getContent());
        return page;
    }

    public <R> Optional<R> optionalOf(Optional<R> value) {
        value.ifPresent(v -> fillAll(List.of(v)));
        return value;
    }

    public <R> List<R> listOf(List<R> list) {
        fillAll(list);
        return list;
    }

    public <R> R oneOf(R bean) {
        if (bean != null) fillAll(List.of(bean));
        return bean;
    }

    public void fillAll(Collection<?> beans) {
        if (beans == null || beans.isEmpty()) return;
        for (Rule rule : rules()) {
            try {
                applyRule(rule, beans);
            } catch (RuntimeException e) {
                // 이름은 부가 정보다. 한 규칙이 실패해도 나머지 규칙과 원본 응답은 그대로 내보낸다.
                log.warn("[ResponseNames] {} 이름 채우기 실패: {}", rule.idProp(), e.getMessage());
            }
        }
    }

    private void applyRule(Rule rule, Collection<?> beans) {
        Set<String> ids = new LinkedHashSet<>();
        List<BeanWrapper> targets = new ArrayList<>();
        for (Object bean : beans) {
            if (bean == null) continue;
            PropertyDescriptor idPd = BeanUtils.getPropertyDescriptor(bean.getClass(), rule.idProp());
            PropertyDescriptor namePd = BeanUtils.getPropertyDescriptor(bean.getClass(), rule.nameProp());
            if (idPd == null || idPd.getReadMethod() == null) continue;
            if (namePd == null || namePd.getWriteMethod() == null || namePd.getReadMethod() == null) continue;
            if (!String.class.equals(namePd.getPropertyType())) continue;

            BeanWrapper wrapper = new BeanWrapperImpl(bean);
            if (rule.whenProp() != null) {
                if (!wrapper.isReadableProperty(rule.whenProp())) continue;
                Object when = wrapper.getPropertyValue(rule.whenProp());
                if (when == null || !rule.whenValue().equals(when.toString())) continue;
            }
            if (wrapper.getPropertyValue(rule.nameProp()) != null) continue;
            Object id = wrapper.getPropertyValue(rule.idProp());
            if (id == null || id.toString().isBlank()) continue;

            ids.add(id.toString());
            targets.add(wrapper);
        }
        if (ids.isEmpty()) return;

        Map<String, String> found = rule.loader().apply(ids);
        if (found.isEmpty()) return;
        for (BeanWrapper wrapper : targets) {
            String name = found.get(wrapper.getPropertyValue(rule.idProp()).toString());
            if (name != null) wrapper.setPropertyValue(rule.nameProp(), name);
        }
    }

    private List<Rule> rules() {
        if (rules == null) rules = buildRules();
        return rules;
    }

    private List<Rule> buildRules() {
        List<Rule> list = new ArrayList<>();

        longRule(list, "orgId", "orgName", names::organizations);
        longRule(list, "parentOrgId", "parentOrgName", names::organizations);
        longRule(list, "salesOrgId", "salesOrgName", names::salesOrganizations);
        longRule(list, "positionId", "positionName", names::positions);
        longRule(list, "jobId", "jobName", names::jobs);
        longRule(list, "storeId", "storeName", names::stores);
        longRule(list, "supplierId", "supplierName", names::suppliers);
        longRule(list, "materialId", "materialName", names::materials);
        longRule(list, "factoryId", "factoryName", names::factories);
        longRule(list, "brandId", "brandName", names::brands);
        longRule(list, "parentBrandId", "parentBrandName", names::brands);
        longRule(list, "categoryId", "categoryName", names::categories);
        longRule(list, "parentCategoryId", "parentCategoryName", names::categories);
        longRule(list, "categoryId", "categoryPath", names::categoryPaths);
        longRule(list, "campaignId", "campaignName", names::campaigns);
        longRule(list, "couponId", "couponName", names::coupons);
        longRule(list, "eventId", "eventName", names::events);
        longRule(list, "promotionId", "promotionName", names::promotions);
        longRule(list, "targetCategoryId", "targetCategoryPath", names::categoryPaths);
        stringRule(list, "costCenterId", "costCenterName", names::costCenters);
        stringRule(list, "assetId", "assetName", names::fixedAssets);
        longRule(list, "policyId", "policyName", names::pricePolicies);
        longRule(list, "collectionId", "collectionName", names::collections);
        longRule(list, "orderItemSeq", "productName", names::orderItemProductNames);

        stringRule(list, "employeeId", "employeeName", names::employees);
        stringRule(list, "evaluatorEmployeeId", "evaluatorEmployeeName", names::employees);
        stringRule(list, "inspectorEmployeeId", "inspectorEmployeeName", names::employees);
        stringRule(list, "managerEmployeeId", "managerEmployeeName", names::employees);
        stringRule(list, "requesterId", "requesterName", names::employees);
        stringRule(list, "approverId", "approverName", names::employees);
        stringRule(list, "warehouseId", "warehouseName", names::warehouses);
        stringRule(list, "fromWarehouseId", "fromWarehouseName", names::warehouses);
        stringRule(list, "toWarehouseId", "toWarehouseName", names::warehouses);
        stringRule(list, "recruitChannelId", "recruitChannelName", names::recruitChannels);
        stringRule(list, "channelId", "channelName", names::channels);
        stringRule(list, "assignedChannelId", "assignedChannelName", names::channels);
        stringRule(list, "productId", "productName", names::products);
        stringRule(list, "productId", "productColor", names::productColors);
        stringRule(list, "productId", "productSize", names::productSizes);
        stringRule(list, "accountId", "accountName", names::accounts);
        stringRule(list, "seasonId", "seasonName", names::seasons);
        stringRule(list, "styleCode", "styleName", names::styles);
        stringRule(list, "claimReasonCd", "claimReasonName", names::claimReasons);
        // 재고 위치: 위치 유형이 '창고'일 때만 창고 이름을 채운다(매장 위치는 ID 그대로).
        list.add(new Rule("locationId", "locationName", ids -> names.warehouses(ids), "locationType", "창고"));
        return list;
    }

    private static void longRule(List<Rule> list, String idProp, String nameProp,
                                 Function<Collection<Long>, Map<Long, String>> loader) {
        list.add(new Rule(idProp, nameProp, ids -> {
            Set<Long> longs = new LinkedHashSet<>();
            for (String id : ids) {
                try {
                    longs.add(Long.valueOf(id.trim()));
                } catch (NumberFormatException ignore) {
                    // 숫자가 아닌 값은 조회 대상에서 제외
                }
            }
            Map<String, String> result = new HashMap<>();
            loader.apply(longs).forEach((k, v) -> result.put(String.valueOf(k), v));
            return result;
        }));
    }

    private static void stringRule(List<Rule> list, String idProp, String nameProp,
                                   Function<Collection<String>, Map<String, String>> loader) {
        list.add(new Rule(idProp, nameProp, ids -> loader.apply(ids)));
    }
}
