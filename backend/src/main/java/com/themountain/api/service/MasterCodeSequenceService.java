package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * String 업무 코드 발급 서비스.
 *
 * - 시퀀스 테이블의 행 잠금으로 동시 발급을 직렬화한다.
 * - 매 발급 때 대상 테이블의 현재 최대값도 확인해 초기 데이터/기존 데이터와 충돌하지 않는다.
 * - 접두사가 같아도 업무 테이블/그룹이 다르면 별도 시퀀스를 사용한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MasterCodeSequenceService {

    private final JdbcTemplate jdbcTemplate;

    private record SequenceDefinition(String outputPrefix, String tableName, String columnName) {}

    private static final Map<String, SequenceDefinition> SEQUENCES = createSequences();
    private static final Map<String, SequenceDefinition> DATE_SEQUENCES = createDateSequences();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;
    private static final long TRACKING_NO_BASE = 100000000000L; // 첫 운송장 100000000001 (항상 12자리)

    private static Map<String, SequenceDefinition> createSequences() {
        Map<String, SequenceDefinition> values = new LinkedHashMap<>();
        values.put("CH", new SequenceDefinition("CH", "dim_recruit_channel", "channel_id"));
        values.put("TR", new SequenceDefinition("TR", "dim_termination_reason", "reason_code"));
        values.put("SALES_CHANNEL", new SequenceDefinition("CH", "dim_channel", "channel_id"));
        values.put("WAREHOUSE", new SequenceDefinition("WH", "dim_warehouse", "warehouse_id"));
        values.put("FIXED_ASSET", new SequenceDefinition("FA", "dim_fixed_asset", "asset_id"));
        values.put("COST_CENTER", new SequenceDefinition("CC", "dim_cost_center", "cost_center_id"));
        return Map.copyOf(values);
    }

    private static Map<String, SequenceDefinition> createDateSequences() {
        Map<String, SequenceDefinition> values = new LinkedHashMap<>();
        values.put("PO", new SequenceDefinition("PO", "fact_purchase_order", "po_id"));
        values.put("MO", new SequenceDefinition("MO", "fact_production_order", "prod_order_id"));
        values.put("LOT", new SequenceDefinition("LOT", "fact_production_lot", "lot_id"));
        values.put("JRN", new SequenceDefinition("JRN", "fact_journal", "journal_id"));
        values.put("PINV", new SequenceDefinition("PINV", "fact_purchase_invoice", "invoice_id"));
        values.put("APR", new SequenceDefinition("APR", "fact_approval", "doc_no"));
        return Map.copyOf(values);
    }

    /** 기존 호출부 호환: 채용 채널(CH), 퇴직 사유(TR)에서 사용한다. */
    @Transactional
    public String nextCode(String prefix) {
        if (!"CH".equals(prefix) && !"TR".equals(prefix)) {
            throw BusinessRuleException.badRequest("지원하지 않는 기존 코드 접두사입니다: " + prefix);
        }
        return nextCode(prefix, prefix);
    }

    /** 지정한 업무 영역의 순번을 발급한다. */
    @Transactional
    public String nextCode(String sequenceKey, String outputPrefix) {
        SequenceDefinition definition = SEQUENCES.get(sequenceKey);
        if (definition == null || !definition.outputPrefix().equals(outputPrefix)) {
            throw BusinessRuleException.badRequest("허용되지 않은 코드 시퀀스입니다: " + sequenceKey);
        }
        return nextCodeFromTable(sequenceKey, outputPrefix, definition.tableName(), definition.columnName());
    }

    /** 계정 유형 및 비용 세부 분류에 따른 접두사를 정하고 계정 ID를 발급한다. */
    @Transactional
    public String nextAccountId(String accountType, String accountCategory) {
        String prefix = accountPrefix(accountType, accountCategory);
        return nextCodeFromTable("ACCOUNT:" + prefix, prefix, "dim_account", "account_id");
    }

    /** 컬렉션에 연결된 시즌을 사용하는 스타일 코드. 컬렉션이 없으면 STY-GEN-###를 발급한다. */
    @Transactional
    public String nextStyleCode(String seasonId) {
        String seasonToken = normalizeSeasonToken(seasonId);
        String outputPrefix = "STY-" + seasonToken + "-";
        return nextCodeFromTable("STYLE:" + seasonToken, outputPrefix, "dim_product_style", "style_code");
    }

    /** 날짜별 업무 번호를 발급한다. */
    @Transactional
    public String nextDateCode(String prefix, LocalDate businessDate) {
        SequenceDefinition definition = DATE_SEQUENCES.get(prefix);
        if (definition == null) {
            throw BusinessRuleException.badRequest("지원하지 않는 날짜형 코드 접두사입니다: " + prefix);
        }

        LocalDate date = businessDate != null ? businessDate : LocalDate.now();
        String dateText = DATE_FORMAT.format(date);
        String sequenceKey = "DATE:" + prefix + ":" + dateText;
        String datePrefix = prefix + "-" + dateText;

        ensureSequenceRow(sequenceKey);
        long currentValue = lockAndRead(sequenceKey);
        long existingMax = findMaxDateSequence(definition.tableName(), definition.columnName(), datePrefix);
        long nextValue = Math.addExact(Math.max(currentValue, existingMax), 1L);
        updateSequence(sequenceKey, nextValue);

        return datePrefix + "-" + formatSequence(nextValue);
    }

    /** 운송장번호(숫자 12자리)를 발급한다. 시퀀스 행 잠금으로 동시 발급을 직렬화하고 기존 운송장 최대값도 확인한다. */
    @Transactional
    public String nextTrackingNo() {
        String sequenceKey = "TRACKING_NO";
        ensureSequenceRow(sequenceKey);
        long currentValue = lockAndRead(sequenceKey);
        long existingMax = findMaxSequence("fact_delivery", "tracking_no", "");
        long nextValue = Math.addExact(Math.max(Math.max(currentValue, existingMax), TRACKING_NO_BASE), 1L);
        updateSequence(sequenceKey, nextValue);
        return String.format(Locale.ROOT, "%012d", nextValue);
    }

    /** 애플리케이션 시작 시 기존 데이터의 최대 순번을 시퀀스 테이블에 반영한다. */
    @Transactional
    public void synchronizeExistingSequences() {
        ensureSequenceTable();
        for (Map.Entry<String, SequenceDefinition> entry : SEQUENCES.entrySet()) {
            SequenceDefinition definition = entry.getValue();
            synchronizeSequence(entry.getKey(), definition.outputPrefix(), definition.tableName(), definition.columnName());
        }

        // 회계 계정은 실제로 사용하는 분류 접두사별 시퀀스를 각각 동기화한다.
        for (String prefix : new String[]{"AST", "LIA", "EQT", "REV", "NOI", "COGS", "LABOR", "MKT", "GEN", "NOE", "TAX"}) {
            synchronizeSequence("ACCOUNT:" + prefix, prefix, "dim_account", "account_id");
        }
    }

    private String nextCodeFromTable(String sequenceKey, String outputPrefix, String tableName, String columnName) {
        ensureSequenceRow(sequenceKey);
        long currentValue = lockAndRead(sequenceKey);
        long existingMax = findMaxSequence(tableName, columnName, outputPrefix);
        long nextValue = Math.addExact(Math.max(currentValue, existingMax), 1L);
        updateSequence(sequenceKey, nextValue);
        return outputPrefix + formatSequence(nextValue);
    }

    private void synchronizeSequence(String sequenceKey, String outputPrefix, String tableName, String columnName) {
        long existingMax = findMaxSequence(tableName, columnName, outputPrefix);
        jdbcTemplate.update(
                "INSERT INTO sys_code_sequence (code_prefix, current_value) VALUES (?, ?) "
                        + "ON DUPLICATE KEY UPDATE current_value = GREATEST(current_value, VALUES(current_value))",
                sequenceKey,
                existingMax
        );
    }

    private void ensureSequenceRow(String sequenceKey) {
        jdbcTemplate.update(
                "INSERT IGNORE INTO sys_code_sequence (code_prefix, current_value) VALUES (?, 0)",
                sequenceKey
        );
    }

    private String accountPrefix(String accountType, String accountCategory) {
        if (accountType == null || accountType.isBlank()) {
            throw BusinessRuleException.badRequest("계정 유형을 입력해야 계정 ID를 자동 생성할 수 있습니다.");
        }
        String type = accountType.trim().toUpperCase(Locale.ROOT);
        return switch (type) {
            case "자산", "ASSET", "AST" -> "AST";
            case "부채", "LIABILITY", "LIA" -> "LIA";
            case "자본", "EQUITY", "EQT" -> "EQT";
            case "수익", "매출", "REVENUE", "REV" -> revenueAccountPrefix(accountCategory);
            case "비용", "판관비", "EXPENSE", "GEN" -> expenseAccountPrefix(accountCategory);
            // 과거/외부 API에서 비용 세부 분류를 accountType으로 전달하던 형식도 호환한다.
            case "원가", "COGS" -> "COGS";
            case "인건비", "LABOR" -> "LABOR";
            case "마케팅", "마케팅비", "MARKETING", "MKT" -> "MKT";
            default -> throw BusinessRuleException.badRequest(
                    "지원하지 않는 계정 유형입니다. 자산/부채/자본/수익/비용 중 선택하세요."
            );
        };
    }

    // 영업외수익만 별도 접두어(NOI)를 쓰고, 영업수익·분류 없음은 기존 REV 를 유지한다.
    private String revenueAccountPrefix(String accountCategory) {
        if (accountCategory == null || accountCategory.isBlank()) return "REV";
        return switch (accountCategory.trim().toUpperCase(Locale.ROOT)) {
            case "영업수익", "REV" -> "REV";
            case "영업외수익", "NOI" -> "NOI";
            default -> throw BusinessRuleException.badRequest("수익 분류는 영업수익, 영업외수익 중 선택하세요.");
        };
    }

    private String expenseAccountPrefix(String accountCategory) {
        if (accountCategory == null || accountCategory.isBlank()) return "GEN";
        String category = accountCategory.trim().toUpperCase(Locale.ROOT);
        return switch (category) {
            case "원가", "COGS" -> "COGS";
            case "인건비", "LABOR" -> "LABOR";
            case "마케팅", "마케팅비", "MARKETING", "MKT" -> "MKT";
            case "판관비", "기타", "기타 비용", "GENERAL", "GEN" -> "GEN";
            case "영업외비용", "NOE" -> "NOE";
            case "법인세비용", "TAX" -> "TAX";
            default -> throw BusinessRuleException.badRequest(
                    "비용 분류는 원가(COGS), 인건비(LABOR), 마케팅비(MKT), 판관비(GEN), 영업외비용, 법인세비용 중 선택하세요."
            );
        };
    }

    private String normalizeSeasonToken(String seasonId) {
        if (seasonId == null || seasonId.isBlank()) return "GEN";
        String value = seasonId.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
        if (value.matches("\\d{4}(SS|FW)")) value = value.substring(2);
        if (!value.matches("\\d{2}(SS|FW)")) {
            throw BusinessRuleException.badRequest("스타일 자동 코드 생성을 위해 시즌은 26SS 또는 26FW 형식이어야 합니다.");
        }
        return value;
    }

    private String formatSequence(long value) {
        return String.format(Locale.ROOT, "%03d", value);
    }

    private void ensureSequenceTable() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS sys_code_sequence (
                    code_prefix VARCHAR(64) NOT NULL,
                    current_value BIGINT NOT NULL DEFAULT 0,
                    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                        ON UPDATE CURRENT_TIMESTAMP,
                    PRIMARY KEY (code_prefix)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
        jdbcTemplate.execute("ALTER TABLE sys_code_sequence MODIFY code_prefix VARCHAR(64) NOT NULL");
    }

    private long lockAndRead(String sequenceKey) {
        Long value = jdbcTemplate.queryForObject(
                "SELECT current_value FROM sys_code_sequence WHERE code_prefix = ? FOR UPDATE",
                Long.class,
                sequenceKey
        );
        return value != null ? value : 0L;
    }

    private void updateSequence(String sequenceKey, long value) {
        int updated = jdbcTemplate.update(
                "UPDATE sys_code_sequence SET current_value = ?, updated_at = CURRENT_TIMESTAMP WHERE code_prefix = ?",
                value,
                sequenceKey
        );
        if (updated != 1) {
            throw BusinessRuleException.badRequest("코드 시퀀스 갱신에 실패했습니다: " + sequenceKey);
        }
    }

    private long findMaxSequence(String tableName, String columnName, String prefix) {
        validateSqlIdentifier(tableName);
        validateSqlIdentifier(columnName);
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(`" + columnName + "`, "
                + (prefix.length() + 1) + ") AS UNSIGNED)), 0) FROM `" + tableName
                + "` WHERE `" + columnName + "` REGEXP ?";
        Long value = jdbcTemplate.queryForObject(sql, Long.class, "^" + prefix + "[0-9]+$");
        return value != null ? value : 0L;
    }

    private long findMaxDateSequence(String tableName, String columnName, String datePrefix) {
        validateSqlIdentifier(tableName);
        validateSqlIdentifier(columnName);
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(`" + columnName + "`, "
                + (datePrefix.length() + 2) + ") AS UNSIGNED)), 0) FROM `" + tableName
                + "` WHERE `" + columnName + "` REGEXP ?";
        Long value = jdbcTemplate.queryForObject(sql, Long.class, "^" + datePrefix + "-[0-9]+$");
        return value != null ? value : 0L;
    }

    private void validateSqlIdentifier(String identifier) {
        if (identifier == null || !identifier.matches("[a-z_]+")) {
            throw BusinessRuleException.badRequest("잘못된 DB 식별자입니다.");
        }
    }
}
