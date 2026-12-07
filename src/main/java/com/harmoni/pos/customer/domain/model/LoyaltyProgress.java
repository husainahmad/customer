package com.harmoni.pos.customer.domain.model;

import lombok.Getter;

import java.time.Instant;

/**
 * A customer's progress towards one recurring loyalty campaign reward.
 * <p>
 * The counter is the number of paid orders recorded since the last voucher was
 * issued. It is reset when the threshold is reached, so the customer starts
 * earning the next reward immediately.
 */
@Getter
public class LoyaltyProgress {

    private final Long id;
    private final long customerId;
    private final long campaignId;
    private int paidCount;
    private Instant lastRewardAt;
    private Instant updatedAt;

    public LoyaltyProgress(Long id, long customerId, long campaignId,
                           int paidCount, Instant lastRewardAt, Instant updatedAt) {
        this.id = id;
        this.customerId = customerId;
        this.campaignId = campaignId;
        this.paidCount = paidCount;
        this.lastRewardAt = lastRewardAt;
        this.updatedAt = updatedAt;
    }

    public static LoyaltyProgress forCustomer(long customerId, long campaignId) {
        return new LoyaltyProgress(null, customerId, campaignId, 0, null, null);
    }

    /**
     * Records one more paid order.
     *
     * @return the new count
     */
    public int increment() {
        paidCount += 1;
        updatedAt = Instant.now();
        return paidCount;
    }

    /**
     * Starts the next reward cycle.
     */
    public void reset() {
        paidCount = 0;
        lastRewardAt = Instant.now();
        updatedAt = Instant.now();
    }
}
