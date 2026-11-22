package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.CustomerSegment;

public interface CustomerSegmentRepository {

    void upsert(CustomerSegment segment);
}
