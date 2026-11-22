package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.LoyaltyAccount;

public record LoyaltyAccountResponse(Long id, Long customerId, int pointsBalance,
                                     int lifetimePoints, String tier) {

    public static LoyaltyAccountResponse from(LoyaltyAccount account) {
        return new LoyaltyAccountResponse(account.getId(), account.getCustomerId(),
                account.getPointsBalance(), account.getLifetimePoints(), account.tier().name());
    }
}
