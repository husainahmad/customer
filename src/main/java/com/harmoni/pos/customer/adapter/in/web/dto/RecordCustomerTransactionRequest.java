package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.application.port.in.RecordCustomerTransactionCommand;
import com.harmoni.pos.customer.domain.model.TransactionItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;

public record RecordCustomerTransactionRequest(
        @NotNull Integer orderId,
        Long customerId,
        Integer storeId,
        @NotNull @DecimalMin("0") BigDecimal totalAmount,
        Date paidAt,
        List<TransactionItem> items,
        String voucherCode,
        Integer brandId) {

    public RecordCustomerTransactionCommand toCommand() {
        return new RecordCustomerTransactionCommand(orderId, customerId, storeId, totalAmount,
                paidAt == null ? Instant.now() : paidAt.toInstant(), items, voucherCode, brandId);
    }
}
