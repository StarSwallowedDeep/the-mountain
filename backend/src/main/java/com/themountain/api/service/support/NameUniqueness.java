package com.themountain.api.service.support;

import com.themountain.api.exception.BusinessRuleException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

/**
 * 마스터 이름 중복 검사. 같은 이름(대소문자·앞뒤 공백 무시)이 이미 있으면 400 으로 막는다.
 * scopeField 를 주면 그 값이 같은 행끼리만 비교한다(예: 컬렉션은 같은 시즌 안에서만 중복 금지).
 * 수정할 때는 currentId 로 자기 자신을 제외한다.
 */
@Component
public class NameUniqueness {
    @PersistenceContext
    private EntityManager entityManager;

    public void check(Class<?> entity, String nameField, String name, String idField, Object currentId, String label) {
        check(entity, nameField, name, idField, currentId, null, null, label);
    }

    public void check(Class<?> entity, String nameField, String name, String idField, Object currentId,
                      String scopeField, Object scopeValue, String label) {
        if (name == null || name.isBlank()) return;
        String entityName = entityManager.getMetamodel().entity(entity).getName();
        StringBuilder jpql = new StringBuilder("select count(e) from " + entityName
                + " e where lower(trim(e." + nameField + ")) = :name");
        if (currentId != null) jpql.append(" and e.").append(idField).append(" <> :id");
        if (scopeField != null) jpql.append(scopeValue == null ? " and e." + scopeField + " is null" : " and e." + scopeField + " = :scope");
        var query = entityManager.createQuery(jpql.toString(), Long.class).setParameter("name", name.trim().toLowerCase());
        if (currentId != null) query.setParameter("id", currentId);
        if (scopeField != null && scopeValue != null) query.setParameter("scope", scopeValue);
        if (query.getSingleResult() > 0) {
            throw BusinessRuleException.badRequest("이미 등록된 " + label + " 이름입니다: " + name.trim());
        }
    }
}
