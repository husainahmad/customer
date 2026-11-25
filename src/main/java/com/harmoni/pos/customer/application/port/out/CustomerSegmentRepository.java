package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.CustomerSegment;

public interface CustomerSegmentRepository {

    void upsert(CustomerSegment segment);

    /**
     * Replaces the retention segment rows for one customer. Spend-tier rows are
     * left untouched. Passing a null code only clears stale retention rows.
     */
    void replaceRetentionSegment(long customerId, String retentionCode, java.math.BigDecimal score);
}
