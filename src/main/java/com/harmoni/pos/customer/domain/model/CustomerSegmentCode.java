package com.harmoni.pos.customer.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Customer segment codes.
 *
 * <p>Spend tiers ({@code NEW}, {@code REGULAR}, {@code LOYAL}, {@code VIP}) describe lifetime value.
 * Retention codes ({@code ONE_TIME}, {@code FREQUENT}, {@code AT_RISK}, {@code LAPSED}) describe
 * visit behaviour and are recomputed by {@code RetentionRecomputeService}.</p>
 */
@Getter
@RequiredArgsConstructor
public enum CustomerSegmentCode {

    NEW("NEW", BigDecimal.ZERO),
    REGULAR("REGULAR", BigDecimal.valueOf(500)),
    LOYAL("LOYAL", BigDecimal.valueOf(2000)),
    VIP("VIP", BigDecimal.valueOf(10000)),
    ONE_TIME("ONE_TIME", BigDecimal.ZERO),
    FREQUENT("FREQUENT", BigDecimal.ZERO),
    AT_RISK("AT_RISK", BigDecimal.ZERO),
    LAPSED("LAPSED", BigDecimal.ZERO);

    public static final Set<String> RETENTION_CODES =
            Set.of(ONE_TIME.code, FREQUENT.code, AT_RISK.code, LAPSED.code);

    public static final Set<String> SPEND_CODES =
            Set.of(NEW.code, REGULAR.code, LOYAL.code, VIP.code);

    private final String code;
    private final BigDecimal minSpend;

    public static CustomerSegmentCode fromTotalSpend(BigDecimal totalSpend) {
        CustomerSegmentCode resolved = NEW;
        BigDecimal spend = totalSpend == null ? BigDecimal.ZERO : totalSpend;
        for (CustomerSegmentCode segment : values()) {
            if (!SPEND_CODES.contains(segment.code)) {
                continue;
            }
            if (spend.compareTo(segment.minSpend) >= 0) {
                resolved = segment;
            }
        }
        return resolved;
    }

    /**
     * Resolves the retention segment for one customer. Lapsed wins over at-risk;
     * a single visit marks a one-time buyer while repeated visits mark a frequent
     * buyer, but only when the customer is still active.
     */
    public static CustomerSegmentCode forRetention(int visitCount, long daysSinceLastVisit,
                                                   int atRiskDays, int lapsedDays) {
        if (visitCount <= 0) {
            return LAPSED;
        }
        if (daysSinceLastVisit >= lapsedDays) {
            return LAPSED;
        }
        if (daysSinceLastVisit >= atRiskDays) {
            return AT_RISK;
        }
        if (visitCount == 1) {
            return ONE_TIME;
        }
        if (visitCount >= 5) {
            return FREQUENT;
        }
        return visitCount >= 2 ? REGULAR : NEW;
    }

    public static boolean isRetention(String code) {
        return code != null && RETENTION_CODES.contains(code);
    }
}
