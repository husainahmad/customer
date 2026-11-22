package com.harmoni.pos.customer.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LoyaltyTier {

    BRONZE(0, 1),
    SILVER(500, 2),
    GOLD(2000, 3),
    PLATINUM(5000, 4);

    private final int minLifetimePoints;
    private final int earnMultiplier;

    public static LoyaltyTier fromPoints(int lifetimePoints) {
        LoyaltyTier resolved = BRONZE;
        for (LoyaltyTier tier : values()) {
            if (lifetimePoints >= tier.minLifetimePoints) {
                resolved = tier;
            }
        }
        return resolved;
    }
}
