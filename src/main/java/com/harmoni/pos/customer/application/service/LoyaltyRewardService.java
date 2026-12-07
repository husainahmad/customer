package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.IssueVoucherUseCase;
import com.harmoni.pos.customer.application.port.in.RedeemVoucherUseCase;
import com.harmoni.pos.customer.application.port.out.CampaignRepository;
import com.harmoni.pos.customer.application.port.out.CampaignRuleRepository;
import com.harmoni.pos.customer.application.port.out.LoyaltyProgressRepository;
import com.harmoni.pos.customer.application.port.out.VoucherRepository;
import com.harmoni.pos.customer.domain.model.Campaign;
import com.harmoni.pos.customer.domain.model.CampaignRule;
import com.harmoni.pos.customer.domain.model.CampaignRuleType;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.LoyaltyProgress;
import com.harmoni.pos.customer.domain.model.Voucher;
import com.harmoni.pos.customer.domain.model.VoucherStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Owns the recurring “every Nth paid order” loyalty reward.
 * <p>
 * Progress is kept per customer and campaign and is reset when a voucher is
 * issued, so the next reward starts earning immediately. Vouchers are ordinary
 * campaign vouchers: they carry the campaign's discount and can be reserved by
 * an order before its total is priced.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class LoyaltyRewardService {

    private final CampaignRepository campaigns;
    private final CampaignRuleRepository rules;
    private final LoyaltyProgressRepository progress;
    private final VoucherRepository vouchers;
    private final IssueVoucherUseCase issueVoucher;
    private final RedeemVoucherUseCase redeemVoucher;

    /**
     * Records a paid order against every running loyalty campaign and issues a
     * voucher when the threshold is reached.
     *
     * @param transaction the paid order, already idempotent by orderId upstream
     */
    public void recordPaidOrder(CustomerTransaction transaction, Integer brandId) {
        Long customerId = transaction.getCustomerId();
        if (customerId == null) {
            return;
        }
        Instant at = transaction.getPaidAt() == null ? Instant.now() : transaction.getPaidAt();
        for (Campaign campaign : campaigns.findRunningAt(at)) {
            if (!matchesBrand(campaign, brandId)) {
                continue;
            }
            int threshold = threshold(campaign.getId());
            if (threshold <= 0) {
                continue;
            }
            LoyaltyProgress loyalty = progress.find(customerId, campaign.getId())
                    .orElseGet(() -> LoyaltyProgress.forCustomer(customerId, campaign.getId()));
            if (loyalty.increment() >= threshold) {
                issueVoucher.issue(campaign.getId(), customerId);
                loyalty.reset();
            }
            progress.save(loyalty);
        }
    }

    /**
     * Redeems the voucher attached to a paid order, idempotently by orderId.
     *
     * @param voucherCode the voucher used, may be blank
     * @param orderId     the paid order
     */
    public void redeemVoucher(String voucherCode, int orderId) {
        if (voucherCode != null && !voucherCode.isBlank()) {
            redeemVoucher.redeem(voucherCode, orderId);
        }
    }

    /**
     * The vouchers a customer can spend on a new order.
     *
     * @param customerId the customer
     * @return active, unexpired vouchers ordered by expiry then code
     */
    @Transactional(readOnly = true)
    public List<Reward> availableRewards(long customerId, Integer brandId) {
        Instant now = Instant.now();
        List<Reward> available = new ArrayList<>();
        for (Voucher voucher : vouchers.findByCustomerIdAndStatus(customerId, VoucherStatus.ACTIVE.name())) {
            if (voucher.getExpiresAt() != null && voucher.getExpiresAt().isBefore(now)) {
                continue;
            }
            Campaign campaign = campaigns.findById(voucher.getCampaignId()).orElse(null);
            if (campaign != null && matchesBrandForRead(campaign, brandId)) {
                available.add(new Reward(voucher, campaign));
            }
        }
        available.sort(Comparator
                .comparing((Reward reward) -> reward.voucher().getExpiresAt(),
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(reward -> reward.voucher().getCode()));
        return available;
    }

    /**
     * Reserves an available voucher for an order so two terminals cannot spend it.
     *
     * @param customerId the customer the voucher belongs to
     * @param code       the voucher code
     * @param orderKey   the order's stable key (order number)
     * @return the reserved reward
     */
    public Reward reserve(long customerId, String code, String orderKey, Integer brandId) {
        Voucher voucher = vouchers.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Voucher not found: " + code));
        if (voucher.getCustomerId() == null || voucher.getCustomerId() != customerId) {
            throw new IllegalArgumentException("Voucher does not belong to customer " + customerId);
        }
        Campaign campaign = campaigns.findById(voucher.getCampaignId())
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found for voucher " + code));
        if (!matchesBrand(campaign, brandId)) {
            throw new IllegalArgumentException("Voucher " + code + " is not valid for brand " + brandId);
        }
        if (!vouchers.reserve(code, orderKey)) {
            throw new IllegalStateException("Voucher is no longer available: " + code);
        }
        Voucher reserved = vouchers.findByCode(code).orElse(voucher);
        return new Reward(reserved, campaign);
    }

    /**
     * Releases a reservation when the order is abandoned or voided.
     *
     * @param code     the voucher code
     * @param orderKey the order's stable key
     */
    public void release(String code, String orderKey) {
        vouchers.release(code, orderKey);
    }

    /**
     * The customer's progress in every campaign that has a threshold rule.
     *
     * @param customerId the customer
     * @return progress rows with their campaign and threshold
     */
    @Transactional(readOnly = true)
    public List<Progress> progress(long customerId, Integer brandId) {
        List<Progress> rows = new ArrayList<>();
        for (LoyaltyProgress row : progress.findByCustomerId(customerId)) {
            Campaign campaign = campaigns.findById(row.getCampaignId()).orElse(null);
            int threshold = threshold(row.getCampaignId());
            if (campaign != null && threshold > 0 && matchesBrandForRead(campaign, brandId)) {
                rows.add(new Progress(row, campaign, threshold));
            }
        }
        return rows;
    }

    private static boolean matchesBrand(Campaign campaign, Integer brandId) {
        return campaign.getBrandId() == null || campaign.getBrandId() < 1
                || (brandId != null && campaign.getBrandId().equals(brandId));
    }

    /** A read with no brand filter shows every campaign; earning/claim stay strict. */
    private static boolean matchesBrandForRead(Campaign campaign, Integer brandId) {
        return brandId == null || matchesBrand(campaign, brandId);
    }

    private int threshold(long campaignId) {
        for (CampaignRule rule : rules.findByCampaignId(campaignId)) {
            if (rule.getRuleType() == CampaignRuleType.PAID_TRANSACTION_COUNT) {
                try {
                    return Integer.parseInt(rule.getRuleValue());
                } catch (NumberFormatException ignored) {
                    return -1;
                }
            }
        }
        return -1;
    }

    /** A voucher together with the campaign that defines its discount. */
    public record Reward(Voucher voucher, Campaign campaign) {
    }

    /** A customer's progress toward one campaign's next reward. */
    public record Progress(LoyaltyProgress progress, Campaign campaign, int threshold) {
    }
}
