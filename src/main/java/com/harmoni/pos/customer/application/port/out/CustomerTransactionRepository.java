package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.CustomerTransaction;

import java.util.Optional;

public interface CustomerTransactionRepository {

    Optional<CustomerTransaction> findByOrderId(Integer orderId);

    CustomerTransaction save(CustomerTransaction transaction);
}
