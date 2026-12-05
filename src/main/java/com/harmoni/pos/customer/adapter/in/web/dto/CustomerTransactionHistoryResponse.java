package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.TransactionItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CustomerTransactionHistoryResponse(Long id, Integer orderId, Long customerId, Integer storeId,
                                                 BigDecimal totalAmount, Instant paidAt,
                                                 List<TransactionItem> items) {

    public static CustomerTransactionHistoryResponse from(CustomerTransaction transaction) {
        return new CustomerTransactionHistoryResponse(
                transaction.getId(), transaction.getOrderId(), transaction.getCustomerId(),
                transaction.getStoreId(), transaction.getTotalAmount(), transaction.getPaidAt(),
                transaction.getItems());
    }
}
