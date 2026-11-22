package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Voucher;

public interface IssueVoucherUseCase {

    Voucher issue(long campaignId, long customerId);
}
