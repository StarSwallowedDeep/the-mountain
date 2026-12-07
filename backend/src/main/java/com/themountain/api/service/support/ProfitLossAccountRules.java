package com.themountain.api.service.support;

import java.util.Locale;

/**
 * 계정(dim_account)의 유형·분류를 손익계산서 항목으로 옮기는 규칙. 손익 분류는 여기 한 곳에서만 정한다.
 * <pre>
 * 수익 유형 + 영업수익(또는 REV 접두어, 분류 없음)  → 매출액
 * 수익 유형 + 영업외수익(NOI)                       → 영업외수익
 * 비용 유형 + 원가(COGS)                            → 매출원가
 * 비용 유형 + 인건비·마케팅비·판관비(LABOR·MKT·GEN)  → 판관비
 * 비용 유형 + 영업외비용(NOE)                       → 영업외비용
 * 비용 유형 + 법인세비용(TAX)                       → 법인세비용
 * </pre>
 * 자산·부채·자본 계정과, 손익 계정이어도 분류를 알 수 없는 계정은 {@code null}(집계 제외)이다.
 */
public final class ProfitLossAccountRules {

    public enum Item { REVENUE, COGS, SGA, NON_OPERATING_INCOME, NON_OPERATING_EXPENSE, INCOME_TAX }

    public static final String CATEGORY_OPERATING_REVENUE = "영업수익";
    public static final String CATEGORY_NON_OPERATING_INCOME = "영업외수익";
    public static final String CATEGORY_NON_OPERATING_EXPENSE = "영업외비용";
    public static final String CATEGORY_INCOME_TAX = "법인세비용";

    private ProfitLossAccountRules() {
    }

    public static boolean isRevenueType(String accountType) {
        String t = upper(accountType);
        return t.equals("수익") || t.equals("매출") || t.equals("REVENUE") || t.equals("REV");
    }

    public static boolean isExpenseType(String accountType) {
        String t = upper(accountType);
        return t.equals("비용") || t.equals("판관비") || t.equals("EXPENSE") || t.equals("GEN");
    }

    /** 자산·부채·자본 유형인지(손익과 무관한 대차대조표 계정). */
    public static boolean isBalanceSheetType(String accountType) {
        String t = upper(accountType);
        return t.equals("자산") || t.equals("ASSET") || t.equals("AST")
                || t.equals("부채") || t.equals("LIABILITY") || t.equals("LIA")
                || t.equals("자본") || t.equals("EQUITY") || t.equals("EQT");
    }

    /** 분류할 수 없으면 null. accountType 이 null 이면(dim_account 에 없는 계정) null. */
    public static Item classify(String accountType, String accountCategory, String accountId) {
        if (accountType == null) return null;
        String type = upper(accountType);
        String category = upper(accountCategory);
        String prefix = prefixOf(accountId);

        if (isRevenueType(type)) {
            if (category.equals("영업외수익") || category.equals("NOI")) return Item.NON_OPERATING_INCOME;
            if (category.equals("영업수익") || category.equals("REV")) return Item.REVENUE;
            // 분류가 비어 있는 과거 계정은 ID 접두어로 판단한다.
            if (category.isEmpty()) {
                if (prefix.equals("NOI")) return Item.NON_OPERATING_INCOME;
                if (prefix.equals("REV")) return Item.REVENUE;
            }
            return null;
        }

        // 과거에는 비용 세부 분류를 계정 유형 자리에 넣던 계정이 있다.
        String expenseKey = isExpenseType(type) ? (category.isEmpty() ? prefix : category) : type;
        return switch (expenseKey) {
            case "COGS", "원가", "매출원가" -> Item.COGS;
            case "LABOR", "인건비", "MKT", "마케팅", "마케팅비", "MARKETING",
                 "GEN", "GENERAL", "판관비", "기타", "기타 비용" -> Item.SGA;
            case "NOE", "영업외비용" -> Item.NON_OPERATING_EXPENSE;
            case "TAX", "법인세비용" -> Item.INCOME_TAX;
            default -> null;
        };
    }

    private static String prefixOf(String accountId) {
        if (accountId == null) return "";
        int dash = accountId.indexOf('-');
        String head = dash > 0 ? accountId.substring(0, dash) : accountId.replaceAll("[0-9_]+$", "");
        return head.toUpperCase(Locale.ROOT);
    }

    private static String upper(String v) {
        return v == null ? "" : v.trim().toUpperCase(Locale.ROOT);
    }
}
