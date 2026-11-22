package com.harmoni.pos.customer.domain.model;

import lombok.Value;

import java.time.Instant;

@Value
public class LoyaltyTransaction {

    Long id;
    Long accountId;
    LoyaltyTransactionType type;
    int points;
    Integer orderId;
    Instant createdAt;

    public static LoyaltyTransaction earn(Long accountId, int points, Integer orderId) {
        return new LoyaltyTransaction(null, accountId, LoyaltyTransactionType.EARN, points, orderId, null);
    }

    public static LoyaltyTransaction redeem(Long accountId, int points) {
        return new LoyaltyTransaction(null, accountId, LoyaltyTransactionType.REDEEM, points, null, null);
    }
}
