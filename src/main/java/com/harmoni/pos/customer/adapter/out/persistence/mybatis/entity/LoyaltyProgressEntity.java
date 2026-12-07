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
public class LoyaltyProgressEntity {

    private Long id;
    private Long customerId;
    private Long campaignId;
    private int paidCount;
    private Instant lastRewardAt;
    private Instant updatedAt;
}
