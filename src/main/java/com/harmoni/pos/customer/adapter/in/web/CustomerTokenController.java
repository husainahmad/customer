package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.CustomerTokenRequest;
import com.harmoni.pos.customer.application.port.in.GetCustomerUseCase;
import com.harmoni.pos.customer.application.port.in.IssueCustomerTokenUseCase;
import com.harmoni.pos.customer.domain.exception.CustomerNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/internal/v1/customer-token")
@RequiredArgsConstructor
public class CustomerTokenController {

    private final GetCustomerUseCase getCustomerUseCase;
    private final IssueCustomerTokenUseCase issueCustomerTokenUseCase;

    /**
     * Exchanges a phone that the caller has already validated through the
     * customer search/create flow for a customer-scoped JWT. The phone is
     * re-checked against the stored customer before a token is issued.
     */
    @Operation(summary = "Issue a customer-scoped access token")
    @PostMapping
    public Map<String, String> issue(@Valid @RequestBody CustomerTokenRequest request) {
        var customer = getCustomerUseCase.getCustomer(request.customerId());
        if (request.phone() == null || !request.phone().equals(customer.getPhone())) {
            throw new IllegalArgumentException("Phone does not match the customer");
        }
        return Map.of("accessToken", issueCustomerTokenUseCase.issue(customer));
    }
}
