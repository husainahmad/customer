package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.TransactionItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RecordCustomerTransactionCommand(Integer orderId, Long customerId, Integer storeId,
                                                BigDecimal totalAmount, Instant paidAt,
                                                List<TransactionItem> items, String voucherCode,
                                                Integer brandId) {
}
