package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.CustomerTransaction;

import java.util.List;
import java.util.Optional;

public interface CustomerTransactionRepository {

    Optional<CustomerTransaction> findByOrderId(Integer orderId);

    List<CustomerTransaction> findByCustomerId(long customerId, Long beforeId, int limit);

    CustomerTransaction save(CustomerTransaction transaction);
}
