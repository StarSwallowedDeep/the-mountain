package com.themountain.api.service.support;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Table;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.HashSet;

/**
 * 모든 리포지토리의 기본 클래스. 목록 조회(findAll(Pageable))에 두 가지를 공통으로 적용한다.
 * - 정렬을 지정하지 않으면 최신 등록순(createdAt 내림차순, 같으면 PK 내림차순)으로 정렬한다.
 * - 요청에 검색어(q)·기간(from, to)이 있으면 같은 리소스의 목록에만 적용한다
 *   (검색어는 저장된 문자열·숫자 열과 ID가 가리키는 마스터의 이름, 기간은 createdAt 기준).
 *   이름 검색은 xxxId 열이 Dim + 이름 규칙(warehouseId → DimWarehouse.warehouseName)으로 마스터를 찾을 수 있을 때만 쓴다.
 */
public class SearchableJpaRepository<T, ID> extends SimpleJpaRepository<T, ID> {

    private static final Pattern SECRET_COLUMN = Pattern.compile("(?i).*(password|hash|secret|token).*");

    private final String resourceKey;
    private final Sort defaultSort;
    private final boolean hasCreatedAt;
    private final boolean hasStatus;
    private final boolean hasResignDate;
    private final boolean hasParentCategory;
    private final String idName;
    private final Class<?> idType;
    private final List<String> textColumns = new ArrayList<>();
    private final List<String> numberColumns = new ArrayList<>();
    private final List<NameLink> nameLinks = new ArrayList<>();

    /** ID 열(attribute)이 가리키는 마스터 엔티티와 그 ID·이름 열. 이름으로 검색할 때 서브쿼리로 쓴다. */
    private record NameLink(String attribute, Class<?> masterClass, Class<?> idType, String masterId, String masterName) {}

    private static final Map<String, String> MASTER_ALIASES = Map.of(
            "org", "Organization", "parentOrg", "Organization",
            "requester", "Employee", "approver", "Employee");
    private static final List<String> ROLE_PREFIXES = List.of("from", "to", "parent", "assigned");

    public SearchableJpaRepository(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        Class<T> type = entityInformation.getJavaType();
        EntityType<T> entityType = entityManager.getMetamodel().entity(type);

        Table table = type.getAnnotation(Table.class);
        this.resourceKey = table == null || table.name().isBlank() ? null : table.name().replace('_', '-');

        boolean createdAt = false;
        boolean status = false;
        boolean resignDate = false;
        boolean parentCategory = false;
        for (SingularAttribute<? super T, ?> attribute : entityType.getSingularAttributes()) {
            if (attribute.getPersistentAttributeType() != Attribute.PersistentAttributeType.BASIC) continue;
            String name = attribute.getName();
            if ("createdAt".equals(name)) createdAt = true;
            if ("resignDate".equals(name)) resignDate = true;
            if ("parentCategoryId".equals(name)) parentCategory = true;
            if ("status".equals(name) && attribute.getJavaType() == String.class) status = true;
            if (SECRET_COLUMN.matcher(name).matches()) continue;
            Class<?> javaType = attribute.getJavaType();
            if (javaType == String.class) {
                textColumns.add(name);
            } else if (javaType == Long.class || javaType == Integer.class || javaType == Short.class) {
                numberColumns.add(name);
            }
        }
        collectNameLinks(entityManager, entityType, entityInformation);
        this.hasCreatedAt = createdAt;
        this.hasStatus = status;
        this.hasResignDate = resignDate;
        this.hasParentCategory = parentCategory;
        SingularAttribute<? super T, ?> pk = entityInformation.getIdAttribute();
        this.idName = pk == null ? null : pk.getName();
        this.idType = pk == null ? null : pk.getJavaType();

        Sort sort = Sort.unsorted();
        if (createdAt) sort = sort.and(Sort.by(Sort.Direction.DESC, "createdAt"));
        SingularAttribute<? super T, ?> idAttribute = entityInformation.getIdAttribute();
        if (idAttribute != null) sort = sort.and(Sort.by(Sort.Direction.DESC, idAttribute.getName()));
        this.defaultSort = sort;
    }

    private void collectNameLinks(EntityManager entityManager, EntityType<T> entityType,
                                  JpaEntityInformation<T, ?> entityInformation) {
        try {
            Map<String, EntityType<?>> masters = new HashMap<>();
            for (EntityType<?> candidate : entityManager.getMetamodel().getEntities()) {
                masters.put(candidate.getName(), candidate);
            }
            SingularAttribute<? super T, ?> ownId = entityInformation.getIdAttribute();
            for (SingularAttribute<? super T, ?> attribute : entityType.getSingularAttributes()) {
                String name = attribute.getName();
                Class<?> javaType = attribute.getJavaType();
                if (attribute.getPersistentAttributeType() != Attribute.PersistentAttributeType.BASIC
                        || !name.endsWith("Id") || name.length() <= 2
                        || (ownId != null && name.equals(ownId.getName()))
                        || (javaType != String.class && javaType != Long.class)) {
                    continue;
                }
                String base = name.substring(0, name.length() - 2);
                String stripped = base;
                for (String prefix : ROLE_PREFIXES) {
                    if (base.length() > prefix.length() && base.startsWith(prefix)
                            && Character.isUpperCase(base.charAt(prefix.length()))) {
                        stripped = Character.toLowerCase(base.charAt(prefix.length())) + base.substring(prefix.length() + 1);
                        break;
                    }
                }
                if (stripped.endsWith("Employee")) stripped = "employee";
                if (stripped.equals("customer")) continue; // 고객은 개인정보라 이름 검색 대상이 아니다.
                String masterName = MASTER_ALIASES.get(stripped);
                if (masterName == null) masterName = Character.toUpperCase(stripped.charAt(0)) + stripped.substring(1);
                EntityType<?> master = masters.get("Dim" + masterName);
                if (master == null || master.getJavaType() == entityType.getJavaType()) continue;

                String idName = null;
                String nameColumn = null;
                Set<String> masterAttributes = new HashSet<>();
                for (SingularAttribute<?, ?> masterAttribute : master.getSingularAttributes()) {
                    masterAttributes.add(masterAttribute.getName());
                    if (masterAttribute.isId() && masterAttribute.getJavaType() == javaType) idName = masterAttribute.getName();
                }
                if (masterAttributes.contains(stripped + "Name")) nameColumn = stripped + "Name";
                else if (masterAttributes.contains("name")) nameColumn = "name";
                if (idName == null || nameColumn == null) continue;
                nameLinks.add(new NameLink(name, master.getJavaType(), javaType, idName, nameColumn));
            }
        } catch (RuntimeException ignored) {
            // 이름 검색은 부가 기능이다. 규칙으로 못 찾으면 ID·저장된 열 검색만 한다.
            nameLinks.clear();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<T> findAll(Pageable pageable) {
        if (pageable.isUnpaged()) return super.findAll(pageable);
        Specification<T> spec = searchSpecification();
        return spec == null ? super.findAll(withDefaultSort(pageable)) : super.findAll(spec, withDefaultSort(pageable));
    }

    /**
     * 고정 조건(예: 비회원 제외)이 있는 목록용. 조건에 요청의 검색어·기간·필터를 함께 걸고 기본 정렬을 적용한다.
     * 파생 쿼리(findByXxx(.., Pageable))는 이 공통 처리를 거치지 않으므로 검색·최신순이 필요한 목록은 이 메서드를 쓴다.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<T> findAll(Specification<T> spec, Pageable pageable) {
        if (pageable.isUnpaged()) return super.findAll(spec, pageable);
        Specification<T> search = searchSpecification();
        Specification<T> combined = spec == null ? search : (search == null ? spec : spec.and(search));
        return super.findAll(combined, withDefaultSort(pageable));
    }

    private Pageable withDefaultSort(Pageable pageable) {
        return pageable.getSort().isSorted() || defaultSort.isUnsorted()
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), defaultSort);
    }

    private Object parseExcludeId(String text) {
        if (text == null || idName == null || idType == null) return null;
        try {
            if (idType == Long.class) return Long.valueOf(text.trim());
            if (idType == Integer.class) return Integer.valueOf(text.trim());
            if (idType == Short.class) return Short.valueOf(text.trim());
            if (idType == String.class) return text;
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }

    private Specification<T> searchSpecification() {
        ListQueryContext.Query query = ListQueryContext.get();
        if (query == null || resourceKey == null || !resourceKey.equals(query.resource())) return null;

        String keyword = query.keyword();
        boolean useKeyword = keyword != null && !keyword.isBlank() && !(textColumns.isEmpty() && numberColumns.isEmpty());
        boolean useFrom = query.from() != null && hasCreatedAt;
        boolean useTo = query.to() != null && hasCreatedAt;
        boolean useStatus = query.status() != null && hasStatus;
        // eq.{열}=값 은 문자열 열(엔티티에 있는 것만)에 정확히 일치하는 행만 남긴다(예: eq.useYn=Y, eq.categoryLevel=대).
        Map<String, String> filters = new HashMap<>();
        if (query.filters() != null) {
            query.filters().forEach((column, value) -> {
                if (textColumns.contains(column)) filters.put(column, value);
            });
        }
        // isNull.{열}=true 는 엔티티에 있는 일반 열(비밀 열 제외)이 NULL 인 행만, excludeId 는 기본키가 그 값인 행을 뺀다.
        List<String> nullColumns = new ArrayList<>();
        if (query.isNull() != null) {
            for (String column : query.isNull()) {
                if (textColumns.contains(column) || numberColumns.contains(column)) nullColumns.add(column);
            }
        }
        Object excludeId = parseExcludeId(query.excludeId());
        // status 열이 없고 퇴사일(resignDate)이 있는 테이블(직원)은 status=active|resigned 를 재직/퇴사 필터로 쓴다.
        boolean useEmployment = query.status() != null && !hasStatus && hasResignDate
                && ("active".equals(query.status()) || "resigned".equals(query.status()));
        // leafOnly=true 는 카테고리 목록에서 하위 카테고리가 없는 행(선택 가능한 말단)만 남긴다.
        boolean useLeaf = query.leafOnly() && hasParentCategory;
        if (!useKeyword && !useFrom && !useTo && !useStatus && !useEmployment && !useLeaf && filters.isEmpty()
                && nullColumns.isEmpty() && excludeId == null) return null;

        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (useKeyword) {
                String pattern = "%" + escapeLike(keyword.trim().toLowerCase()) + "%";
                List<Predicate> any = new ArrayList<>();
                for (String column : textColumns) {
                    any.add(cb.like(cb.lower(root.<String>get(column)), pattern, '\\'));
                }
                for (String column : numberColumns) {
                    any.add(cb.like(root.get(column).as(String.class), pattern, '\\'));
                }
                for (NameLink link : nameLinks) {
                    any.add(nameMatches(root, cq, cb, link, pattern));
                }
                predicates.add(cb.or(any.toArray(new Predicate[0])));
            }
            if (useStatus) {
                predicates.add(cb.equal(root.<String>get("status"), query.status()));
            }
            filters.forEach((column, value) -> predicates.add(cb.equal(root.<String>get(column), value)));
            nullColumns.forEach(column -> predicates.add(cb.isNull(root.get(column))));
            if (excludeId != null) predicates.add(cb.notEqual(root.get(idName), excludeId));
            if (useLeaf) {
                Subquery<Long> child = cq.subquery(Long.class);
                Root<?> childRoot = child.from(root.getJavaType());
                child.select(childRoot.<Long>get("categoryId"));
                child.where(cb.equal(childRoot.<Long>get("parentCategoryId"), root.<Long>get("categoryId")));
                predicates.add(cb.not(cb.exists(child)));
            }
            if (useEmployment) {
                predicates.add("active".equals(query.status())
                        ? cb.isNull(root.get("resignDate"))
                        : cb.isNotNull(root.get("resignDate")));
            }
            if (useFrom) {
                predicates.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("createdAt"), query.from().atStartOfDay()));
            }
            if (useTo) {
                predicates.add(cb.lessThan(root.<LocalDateTime>get("createdAt"), query.to().plusDays(1).atStartOfDay()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /** ID 열이 가리키는 마스터의 이름이 검색어와 맞는 행. 서브쿼리 타입을 ID 열 타입과 같게 만들어야 한다. */
    @SuppressWarnings("unchecked")
    private static <X> Predicate nameMatches(Root<?> root, CriteriaQuery<?> cq, CriteriaBuilder cb,
                                             NameLink link, String pattern) {
        Subquery<X> sub = cq.subquery((Class<X>) link.idType());
        Root<?> master = sub.from(link.masterClass());
        sub.select(master.<X>get(link.masterId()));
        sub.where(cb.like(cb.lower(master.<String>get(link.masterName())), pattern, '\\'));
        return root.<X>get(link.attribute()).in(sub);
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
