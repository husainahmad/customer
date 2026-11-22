package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CustomerMetric;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.Insight;

import java.util.List;

public interface GenerateInsightsUseCase {

    List<Insight> generateForTransaction(CustomerTransaction transaction, CustomerMetric metric, String segment);

    List<Insight> refresh(long customerId);
}
