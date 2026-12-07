package com.harmoni.pos.customer.application.port.in;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Configuration of a recurring paid-order loyalty campaign.
 *
 * @param code          unique campaign code
 * @param name          operator-facing name
 * @param brandId       owning brand, or null for all brands
 * @param discountType  PERCENTAGE or FIXED_AMOUNT
 * @param discountValue discount magnitude
 * @param threshold     number of paid orders that earns a voucher
 * @param startAt       optional campaign start
 * @param endAt         optional campaign end, also the voucher expiry
 */
public record CreateLoyaltyCampaignCommand(String code, String name, Integer brandId,
                                           String discountType, BigDecimal discountValue,
                                           int threshold, Instant startAt, Instant endAt) {
}
