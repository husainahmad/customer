package com.harmoni.pos.customer.domain.model;

import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Value
public class CustomerTransaction {

    Long id;
    Integer orderId;
    Long customerId;
    Integer storeId;
    BigDecimal totalAmount;
    Instant paidAt;
    List<TransactionItem> items;
    Instant createdAt;

    public static CustomerTransaction newTransaction(Integer orderId, Long customerId, Integer storeId,
                                                     BigDecimal totalAmount, Instant paidAt,
                                                     List<TransactionItem> items) {
        return new CustomerTransaction(null, orderId, customerId, storeId, totalAmount,
                paidAt, items == null ? List.of() : items, null);
    }
}
