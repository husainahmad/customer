package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CustomerTransaction;

public record CustomerTransactionResult(CustomerTransaction transaction, boolean created) {
}
