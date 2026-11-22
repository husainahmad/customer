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
public class InsightEntity {

    private Long id;
    private Long customerId;
    private String type;
    private String title;
    private String body;
    private BigDecimal confidence;
    private Instant generatedAt;
}
