package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Insight;

import java.util.List;

public interface GetInsightsUseCase {

    List<Insight> byCustomer(long customerId);
}
