package com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyAccountEntity {

    private Long id;
    private Long customerId;
    private int pointsBalance;
    private int lifetimePoints;
    private String tier;
}
