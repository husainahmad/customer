package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.Voucher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface VoucherRepository {

    Voucher save(Voucher voucher);

    Optional<Voucher> findByCode(String code);

    List<Voucher> findByCustomerId(long customerId);

    boolean existsRedemptionByOrderId(int orderId);

    void recordRedemption(long voucherId, int orderId);

    long countByCampaignAndStatus(long campaignId, String status);

    long countByCampaign(long campaignId);

    long countRedeemedCustomers(long campaignId);

    BigDecimal revenueByCampaign(long campaignId);

    long countRecentByCustomer(long customerId, Instant since);

    List<Long> findCustomerIdsByCampaign(long campaignId, int limit);
}
