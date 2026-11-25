package com.harmoni.pos.customer.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Getter
public class CustomerMetric {

    private final Long id;
    private final long customerId;
    private BigDecimal totalSpend;
    private int visitCount;
    private BigDecimal avgOrderValue;
    private Instant lastVisitAt;
    private Integer favoriteCategoryId;
    private BigDecimal churnScore;

    public CustomerMetric(Long id, long customerId, BigDecimal totalSpend, int visitCount,
                          BigDecimal avgOrderValue, Instant lastVisitAt, Integer favoriteCategoryId) {
        this(id, customerId, totalSpend, visitCount, avgOrderValue, lastVisitAt,
                favoriteCategoryId, BigDecimal.ZERO);
    }

    public CustomerMetric(Long id, long customerId, BigDecimal totalSpend, int visitCount,
                          BigDecimal avgOrderValue, Instant lastVisitAt, Integer favoriteCategoryId,
                          BigDecimal churnScore) {
        this.id = id;
        this.customerId = customerId;
        this.totalSpend = totalSpend;
        this.visitCount = visitCount;
        this.avgOrderValue = avgOrderValue;
        this.lastVisitAt = lastVisitAt;
        this.favoriteCategoryId = favoriteCategoryId;
        this.churnScore = churnScore;
    }

    public static CustomerMetric forCustomer(long customerId) {
        return new CustomerMetric(null, customerId, BigDecimal.ZERO, 0, BigDecimal.ZERO, null, null);
    }

    public void record(BigDecimal amount, Instant paidAt, Integer favoriteCategoryId) {
        BigDecimal spend = amount == null ? BigDecimal.ZERO : amount;
        totalSpend = totalSpend.add(spend);
        visitCount += 1;
        avgOrderValue = totalSpend.divide(BigDecimal.valueOf(visitCount), 2, RoundingMode.HALF_UP);
        if (paidAt != null && (lastVisitAt == null || paidAt.isAfter(lastVisitAt))) {
            lastVisitAt = paidAt;
        }
        if (favoriteCategoryId != null) {
            this.favoriteCategoryId = favoriteCategoryId;
        }
        churnScore = calculateChurnScore();
    }

    public long daysSinceLastVisit() {
        if (lastVisitAt == null) {
            return Long.MAX_VALUE;
        }
        return Math.max(0, ChronoUnit.DAYS.between(lastVisitAt, Instant.now()));
    }

    /**
     * Recomputes the churn score from recency only. A customer with no visit is
     * fully churned (1.0); otherwise the score grows linearly with days idle
     * until it reaches 1.0 at {@code lapsedDays}.
     */
    public void recomputeChurn(int lapsedDays) {
        if (lastVisitAt == null) {
            churnScore = BigDecimal.ONE.setScale(4, RoundingMode.HALF_UP);
            return;
        }
        long days = daysSinceLastVisit();
        double score = Math.min(1.0, (double) days / Math.max(1, lapsedDays));
        churnScore = BigDecimal.valueOf(score).setScale(4, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateChurnScore() {
        double score = Math.max(0.0, 1.0 - (visitCount / 10.0));
        if (lastVisitAt != null) {
            long days = Math.max(0, ChronoUnit.DAYS.between(lastVisitAt, Instant.now()));
            score += Math.min(0.5, days / 60.0);
        }
        return BigDecimal.valueOf(Math.min(1.0, score)).setScale(4, RoundingMode.HALF_UP);
    }

    public CustomerSegmentCode segment() {
        return CustomerSegmentCode.fromTotalSpend(totalSpend);
    }
}
