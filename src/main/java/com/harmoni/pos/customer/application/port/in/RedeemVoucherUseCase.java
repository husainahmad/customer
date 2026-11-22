package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Voucher;

public interface RedeemVoucherUseCase {

    Voucher redeem(String code, int orderId);
}
