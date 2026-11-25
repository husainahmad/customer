package com.harmoni.pos.customer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Data
@ConfigurationProperties(prefix = "harmoni.retention")
public class RetentionProperties {

    /** Days since the last visit before a customer becomes AT_RISK. */
    private int atRiskDays = 30;

    /** Days since the last visit before a customer becomes LAPSED. */
    private int lapsedDays = 60;

    /** Nightly recompute schedule (Spring cron). */
    private String recomputeCron = "0 0 2 * * *";

    /** When false the scheduled recompute is skipped (manual runs still work). */
    private boolean recomputeEnabled = true;

    /** Minimum days between two retention vouchers for the same customer. */
    private int frequencyDays = 14;

    /** Maximum discount exposure allowed for one audience approval. */
    private BigDecimal maxDiscountExposure = new BigDecimal("5000000");

    /** Maximum customers processed in one bulk issue call. */
    private int bulkBatchLimit = 500;

    /** Window used to estimate historical voucher redemption rate. */
    private int redemptionWindowDays = 90;
}
