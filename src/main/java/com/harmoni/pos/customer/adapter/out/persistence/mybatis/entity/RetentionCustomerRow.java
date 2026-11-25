package com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetentionCustomerRow {
    private long customerId;
    private Integer brandId;
    private String segment;
    private Instant lastVisitAt;
    private int visitCount;
    private BigDecimal totalSpend;
    private BigDecimal avgOrderValue;
    private BigDecimal churnScore;
    private long daysSinceLastVisit;
}
