package com.harmoni.pos.customer.domain.model;

import com.harmoni.pos.customer.domain.exception.InvalidLoyaltyRedemptionException;
import lombok.Getter;

@Getter
public class LoyaltyAccount {

    private final Long id;
    private final Long customerId;
    private int pointsBalance;
    private int lifetimePoints;

    public LoyaltyAccount(Long id, Long customerId, int pointsBalance, int lifetimePoints) {
        this.id = id;
        this.customerId = customerId;
        this.pointsBalance = pointsBalance;
        this.lifetimePoints = lifetimePoints;
    }

    public static LoyaltyAccount forCustomer(long customerId) {
        return new LoyaltyAccount(null, customerId, 0, 0);
    }

    public LoyaltyTier tier() {
        return LoyaltyTier.fromPoints(lifetimePoints);
    }

    public int earn(int points) {
        if (points <= 0) {
            return 0;
        }
        pointsBalance += points;
        lifetimePoints += points;
        return points;
    }

    public void redeem(int points) {
        if (points <= 0) {
            throw new InvalidLoyaltyRedemptionException("Redemption points must be positive");
        }
        if (points > pointsBalance) {
            throw new InvalidLoyaltyRedemptionException(
                    "Insufficient points: balance " + pointsBalance + ", requested " + points);
        }
        pointsBalance -= points;
    }
}
