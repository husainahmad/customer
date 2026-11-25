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
public class CustomerMetricEntity {

    private Long id;
    private Long customerId;
    private BigDecimal totalSpend;
    private int visitCount;
    private BigDecimal avgOrderValue;
    private Instant lastVisitAt;
    private Integer favoriteCategoryId;
    private BigDecimal churnScore;
    private Integer brandId;
}
