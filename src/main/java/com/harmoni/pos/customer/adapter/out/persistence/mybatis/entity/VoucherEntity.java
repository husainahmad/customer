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
public class VoucherEntity {

    private Long id;
    private String code;
    private Long campaignId;
    private Long customerId;
    private String status;
    private Instant expiresAt;
    private Instant redeemedAt;
    private String reservedOrderKey;
}
