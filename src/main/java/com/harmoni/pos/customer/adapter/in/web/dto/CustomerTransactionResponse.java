package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.port.in.CustomerTransactionResult;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.TransactionItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CustomerTransactionResponse(Long id, Integer orderId, Long customerId, Integer storeId,
                                          BigDecimal totalAmount, Instant paidAt,
                                          List<TransactionItem> items, boolean created) {

    public static CustomerTransactionResponse from(CustomerTransactionResult result) {
        CustomerTransaction transaction = result.transaction();
        return new CustomerTransactionResponse(
                transaction.getId(), transaction.getOrderId(), transaction.getCustomerId(),
                transaction.getStoreId(), transaction.getTotalAmount(), transaction.getPaidAt(),
                transaction.getItems(), result.created());
    }
}
