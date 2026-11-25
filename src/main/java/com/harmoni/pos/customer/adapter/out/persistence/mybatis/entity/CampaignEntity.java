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
public class CampaignEntity {

    private Long id;
    private String code;
    private String name;
    private String type;
    private String status;
    private Integer brandId;
    private String discountType;
    private BigDecimal discountValue;
    private Instant startAt;
    private Instant endAt;
}
