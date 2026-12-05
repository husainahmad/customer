package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CustomerTransaction;

import java.util.List;

/**
 * One cursor page of a customer's transactions. {@code nextCursor} is the id to
 * pass back as {@code beforeId} for the next page, or {@code null} on the last.
 */
public record CustomerTransactionPage(List<CustomerTransaction> transactions,
                                      Long nextCursor,
                                      boolean hasMore) {
}
