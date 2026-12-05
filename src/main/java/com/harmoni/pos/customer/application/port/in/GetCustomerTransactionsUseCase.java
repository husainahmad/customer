package com.harmoni.pos.customer.application.port.in;

public interface GetCustomerTransactionsUseCase {

    CustomerTransactionPage history(long customerId, Long beforeId, Integer limit);
}
