package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Customer;

public interface IssueCustomerTokenUseCase {

    /** Exchanges an already-validated customer for a short-lived access token. */
    String issue(Customer customer);
}
