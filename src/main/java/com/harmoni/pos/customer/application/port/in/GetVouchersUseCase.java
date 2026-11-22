package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Voucher;

import java.util.List;

public interface GetVouchersUseCase {

    List<Voucher> byCustomer(long customerId);
}
