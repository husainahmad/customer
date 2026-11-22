package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.Voucher;

import java.util.List;
import java.util.Optional;

public interface VoucherRepository {

    Voucher save(Voucher voucher);

    Optional<Voucher> findByCode(String code);

    List<Voucher> findByCustomerId(long customerId);

    boolean existsRedemptionByOrderId(int orderId);

    void recordRedemption(long voucherId, int orderId);
}
