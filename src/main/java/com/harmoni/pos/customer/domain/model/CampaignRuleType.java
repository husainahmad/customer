package com.harmoni.pos.customer.domain.model;

public enum CampaignRuleType {
    MIN_SPEND,
    SEGMENT,
    CATEGORY,
    /** Recurring loyalty threshold: issue the campaign's voucher after N paid orders. */
    PAID_TRANSACTION_COUNT
}
