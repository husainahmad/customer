package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CustomerTransaction;

public interface RecordCustomerTransactionUseCase {

    CustomerTransactionResult record(RecordCustomerTransactionCommand command);
}
