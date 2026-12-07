package com.themountain.api.service.support;

import com.themountain.api.exception.ReferenceInUseException.Usage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 어떤 데이터를 다른 데이터가 쓰고 있는지 찾는다.
 * <p>
 * DB 외래키가 없으므로 엔티티를 훑어서, 삭제 대상의 기본키와 이름·타입이 같은 필드를 가진
 * 다른 엔티티의 행 수를 센다. 자기 자신의 기본키인 엔티티는 제외한다.
 * 이름이 같아도 의미가 다른 필드는 {@link #IGNORED_ATTRIBUTES}로 뺀다.
 * </p>
 */
@Component
public class ReferenceUsageService {
    /** 테이블마다 의미가 달라 같은 이름으로 참조를 판단할 수 없는 필드. */
    private static final Set<String> IGNORED_ATTRIBUTES = Set.of("statusCode", "id");

    /** 부모와 함께 지워지는 자식. 부모 테이블 → 사용 내역에서 빼는 자식 리소스. */
    private static final Map<String, Set<String>> CASCADE_CHILDREN = Map.of(
            "dim_product_master", Set.of("dim-product-option", "dim-product"),
            "dim_promotion", Set.of("dim-promotion-product"),
            "dim_event", Set.of("mart-event-sales")
    );

    /**
     * 이름이 달라도 같은 대상을 가리키는 필드. 대상 테이블 → (엔티티 이름, 필드 이름, 비교할 값의 대상 필드 이름).
     * 비교할 값이 null이면 기본키 값과 비교하고, 아니면 대상 행의 그 필드 값(예: colorName)과 비교한다.
     */
    private static final Map<String, List<Alias>> ALIAS_REFERENCES = Map.ofEntries(
            Map.entry("dim_product", List.of(new Alias("DimProductOption", "skuProductId", null))),
            Map.entry("dim_warehouse", List.of(
                    new Alias("FactTransfer", "fromWarehouseId", null),
                    new Alias("FactTransfer", "toWarehouseId", null))),
            Map.entry("dim_organization", List.of(
                    new Alias("HistEmployment", "fromOrgId", null),
                    new Alias("HistEmployment", "toOrgId", null))),
            Map.entry("dim_job", List.of(
                    new Alias("HistEmployment", "fromJobId", null),
                    new Alias("HistEmployment", "toJobId", null))),
            Map.entry("dim_position", List.of(
                    new Alias("HistEmployment", "fromPositionId", null),
                    new Alias("HistEmployment", "toPositionId", null))),
            Map.entry("dim_termination_reason", List.of(new Alias("HistEmployment", "terminationReasonCode", null))),
            Map.entry("dim_recruit_channel", List.of(new Alias("FactRecruitment", "recruitChannelId", null))),
            Map.entry("dim_category", List.of(new Alias("DimEvent", "targetCategoryId", null))),
            Map.entry("dim_channel", List.of(new Alias("MartSalesRepPerformance", "assignedChannelId", null))),
            Map.entry("dim_season", List.of(
                    new Alias("DimProductMaster", "season", null),
                    new Alias("DimProduct", "season", null))),
            Map.entry("dim_product_color", List.of(
                    new Alias("DimProductOption", "color", "colorName"),
                    new Alias("DimProduct", "color", "colorName"),
                    new Alias("FactCart", "color", "colorName"),
                    new Alias("FactSalesOrderItem", "color", "colorName"))),
            Map.entry("dim_product_size", List.of(
                    new Alias("DimProductOption", "size", "sizeName"),
                    new Alias("DimProduct", "size", "sizeName"),
                    new Alias("FactCart", "size", "sizeName"),
                    new Alias("FactSalesOrderItem", "size", "sizeName")))
    );

    /** 기본키 이름이 다른 의미의 필드와 겹쳐 이름 일치로 판단할 수 없는 대상: 위 별칭만 쓴다. */
    private static final Set<String> ALIAS_ONLY_TABLES = Set.of("dim_recruit_channel");

    /** 이름은 같지만 대상을 가리키지 않는 엔티티. 대상 테이블 → 제외할 엔티티 이름. */
    private static final Map<String, Set<String>> IGNORED_ENTITIES = Map.of(
            "dim_leave_policy", Set.of("HistProductPrice")
    );

    private record Alias(String entityName, String attributeName, String valueAttribute) {
    }

    @PersistenceContext
    private EntityManager entityManager;

    /** 테이블 이름(예: dim_store)으로 엔티티를 찾는다. */
    public Optional<EntityType<?>> findEntityByTable(String tableName) {
        for (EntityType<?> type : entityManager.getMetamodel().getEntities()) {
            Table table = type.getJavaType().getAnnotation(Table.class);
            if (table != null && table.name().equalsIgnoreCase(tableName)) return Optional.of(type);
        }
        return Optional.empty();
    }

    /** 대상 행이 있는지. 없으면 삭제 요청은 컨트롤러가 404로 처리하도록 넘긴다. */
    @Transactional(readOnly = true)
    public boolean exists(EntityType<?> type, Object id) {
        return entityManager.find(type.getJavaType(), id) != null;
    }

    /** 기본키 값의 타입(Long/String)에 맞춰 경로의 문자열을 변환한다. 변환할 수 없으면 empty. */
    public Optional<Object> convertId(EntityType<?> type, String raw) {
        Class<?> idType = type.getIdType().getJavaType();
        try {
            if (idType == Long.class) return Optional.of(Long.valueOf(raw));
            if (idType == String.class) return Optional.of(raw);
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    /** 삭제 대상을 참조하는 다른 엔티티와 건수. 부모와 함께 지워지는 자식은 제외한다. */
    @Transactional(readOnly = true)
    public List<Usage> findUsages(EntityType<?> target, Object id) {
        SingularAttribute<?, ?> idAttribute = idAttributeOf(target);
        if (idAttribute == null) return List.of();
        String name = idAttribute.getName();
        if (IGNORED_ATTRIBUTES.contains(name)) return List.of();
        Class<?> javaType = idAttribute.getJavaType();
        String targetTable = tableNameOf(target);
        Set<String> cascade = CASCADE_CHILDREN.getOrDefault(targetTable, Set.of());

        Set<String> ignored = IGNORED_ENTITIES.getOrDefault(targetTable, Set.of());
        boolean aliasOnly = ALIAS_ONLY_TABLES.contains(targetTable);

        List<Usage> usages = new ArrayList<>();
        for (EntityType<?> other : entityManager.getMetamodel().getEntities()) {
            if (aliasOnly) break;
            if (other.getJavaType().equals(target.getJavaType())) continue;
            if (cascade.contains(resourceOf(other))) continue;
            if (ignored.contains(other.getName())) continue;
            Attribute<?, ?> attribute = findAttribute(other, name);
            if (attribute == null || !attribute.getJavaType().equals(javaType)) continue;
            if (attribute instanceof SingularAttribute<?, ?> singular && singular.isId() && other.hasSingleIdAttribute()) continue;
            addUsage(usages, other, name, id);
        }

        for (Alias alias : ALIAS_REFERENCES.getOrDefault(targetTable, List.of())) {
            Object value = id;
            if (alias.valueAttribute() != null) {
                List<?> found = entityManager
                        .createQuery("select t." + alias.valueAttribute() + " from " + target.getName()
                                + " t where t." + name + " = :id")
                        .setParameter("id", id)
                        .getResultList();
                if (found.isEmpty() || found.get(0) == null) continue;
                value = found.get(0);
            }
            Object compare = value;
            entityManager.getMetamodel().getEntities().stream()
                    .filter((entity) -> entity.getName().equals(alias.entityName()))
                    .filter((entity) -> !cascade.contains(resourceOf(entity)))
                    .findFirst()
                    .ifPresent((entity) -> addUsage(usages, entity, alias.attributeName(), compare));
        }
        return usages;
    }

    private void addUsage(List<Usage> usages, EntityType<?> entity, String attributeName, Object id) {
        long count = entityManager
                .createQuery("select count(e) from " + entity.getName() + " e where e." + attributeName + " = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
        if (count <= 0) return;
        String resource = resourceOf(entity);
        for (int i = 0; i < usages.size(); i++) {
            if (usages.get(i).resource().equals(resource)) {
                usages.set(i, new Usage(resource, usages.get(i).count() + count));
                return;
            }
        }
        usages.add(new Usage(resource, count));
    }

    private SingularAttribute<?, ?> idAttributeOf(EntityType<?> type) {
        if (!type.hasSingleIdAttribute()) return null;
        return type.getId(type.getIdType().getJavaType());
    }

    private Attribute<?, ?> findAttribute(EntityType<?> type, String name) {
        try {
            return type.getAttribute(name);
        } catch (IllegalArgumentException e) {
            // @IdClass 엔티티의 키 일부는 getAttribute 대신 id 속성 목록에서 찾는다.
            if (!type.hasSingleIdAttribute()) {
                for (SingularAttribute<?, ?> idPart : type.getIdClassAttributes()) {
                    if (idPart.getName().equals(name)) return idPart;
                }
            }
            return null;
        }
    }

    private String tableNameOf(EntityType<?> type) {
        Table table = type.getJavaType().getAnnotation(Table.class);
        return (table != null ? table.name() : type.getName()).toLowerCase();
    }

    /** 엔티티의 테이블 이름을 화면 리소스 이름으로 바꾼다(fact_payment → fact-payment). */
    private String resourceOf(EntityType<?> type) {
        Table table = type.getJavaType().getAnnotation(Table.class);
        String name = table != null ? table.name() : type.getName();
        return name.toLowerCase().replace('_', '-');
    }
}
