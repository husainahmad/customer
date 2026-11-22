package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.LoyaltyTransaction;

import java.time.Instant;

public record LoyaltyTransactionResponse(Long id, String type, int points, Integer orderId, Instant createdAt) {

    public static LoyaltyTransactionResponse from(LoyaltyTransaction transaction) {
        return new LoyaltyTransactionResponse(transaction.getId(), transaction.getType().name(),
                transaction.getPoints(), transaction.getOrderId(), transaction.getCreatedAt());
    }
}
