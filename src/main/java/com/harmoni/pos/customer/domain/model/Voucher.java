package com.harmoni.pos.customer.domain.model;

import lombok.Value;

import java.time.Instant;

@Value
public class Voucher {

    Long id;
    String code;
    Long campaignId;
    Long customerId;
    VoucherStatus status;
    Instant expiresAt;
    Instant redeemedAt;

    public static Voucher issue(String code, Long campaignId, Long customerId, Instant expiresAt) {
        return new Voucher(null, code, campaignId, customerId, VoucherStatus.ACTIVE, expiresAt, null);
    }

    public Voucher redeem(Instant at) {
        if (status != VoucherStatus.ACTIVE && status != VoucherStatus.RESERVED) {
            throw new com.harmoni.pos.customer.domain.exception.InvalidVoucherRedemptionException(
                    "Voucher is not redeemable: " + code);
        }
        if (expiresAt != null && at.isAfter(expiresAt)) {
            throw new com.harmoni.pos.customer.domain.exception.InvalidVoucherRedemptionException(
                    "Voucher has expired: " + code);
        }
        return new Voucher(id, code, campaignId, customerId, VoucherStatus.REDEEMED, expiresAt, at);
    }
}
