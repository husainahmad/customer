package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.port.in.CustomerTransactionPage;

import java.util.List;

/**
 * One cursor page of a customer's transaction history. Pass {@code nextCursor}
 * back as {@code beforeId} to append the next page.
 */
public record CustomerTransactionPageResponse(List<CustomerTransactionHistoryResponse> transactions,
                                              Long nextCursor,
                                              boolean hasMore) {

    public static CustomerTransactionPageResponse from(CustomerTransactionPage page) {
        return new CustomerTransactionPageResponse(
                page.transactions().stream()
                        .map(CustomerTransactionHistoryResponse::from)
                        .toList(),
                page.nextCursor(),
                page.hasMore());
    }
}
