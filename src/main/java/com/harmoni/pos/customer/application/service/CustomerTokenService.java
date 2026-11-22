package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.adapter.out.security.CustomerTokenIssuer;
import com.harmoni.pos.customer.application.port.in.IssueCustomerTokenUseCase;
import com.harmoni.pos.customer.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerTokenService implements IssueCustomerTokenUseCase {

    private final CustomerTokenIssuer issuer;

    @Override
    public String issue(Customer customer) {
        return issuer.issue(customer);
    }
}
