package com.harmoni.pos.customer.domain.model;

import java.math.BigDecimal;

public record CampaignPerformance(long campaignId, long issued, long redeemed,
                                  double redemptionRate, BigDecimal revenue,
                                  long reactivatedCustomers) {
}
