package com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitEntity {

    private Long id;
    private Long customerId;
    private Integer storeId;
    private String visitToken;
    private Instant startedAt;
    private Instant endedAt;
}
