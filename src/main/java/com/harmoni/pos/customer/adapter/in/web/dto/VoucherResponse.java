package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.Voucher;

import java.time.Instant;

public record VoucherResponse(Long id, String code, Long campaignId, Long customerId,
                              String status, Instant expiresAt, Instant redeemedAt) {

    public static VoucherResponse from(Voucher voucher) {
        return new VoucherResponse(voucher.getId(), voucher.getCode(), voucher.getCampaignId(),
                voucher.getCustomerId(), voucher.getStatus().name(),
                voucher.getExpiresAt(), voucher.getRedeemedAt());
    }
}
