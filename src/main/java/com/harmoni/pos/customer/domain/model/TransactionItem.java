package com.harmoni.pos.customer.domain.model;

import java.math.BigDecimal;

public record TransactionItem(Integer productId, Integer categoryId,
                              BigDecimal amount, BigDecimal discountAmount) {
}
