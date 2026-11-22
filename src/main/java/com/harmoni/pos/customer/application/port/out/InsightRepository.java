package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.Insight;

import java.util.List;

public interface InsightRepository {

    Insight save(Insight insight);

    List<Insight> findByCustomerId(long customerId);
}
