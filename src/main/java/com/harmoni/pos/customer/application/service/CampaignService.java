package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.ActivateCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.CreateCampaignCommand;
import com.harmoni.pos.customer.application.port.in.CreateCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.CreateLoyaltyCampaignCommand;
import com.harmoni.pos.customer.application.port.in.CreateLoyaltyCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.CreateRetentionCampaignCommand;
import com.harmoni.pos.customer.application.port.in.CreateRetentionCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.EvaluateCampaignsUseCase;
import com.harmoni.pos.customer.application.port.in.GetCustomerUseCase;
import com.harmoni.pos.customer.application.port.in.GetVouchersUseCase;
import com.harmoni.pos.customer.application.port.in.ListCampaignsUseCase;
import com.harmoni.pos.customer.application.port.in.ListLoyaltyCampaignsUseCase;
import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyCampaignResponse;
import com.harmoni.pos.customer.application.port.in.IssueVoucherUseCase;
import com.harmoni.pos.customer.application.port.in.RedeemVoucherUseCase;
import com.harmoni.pos.customer.application.port.out.CampaignRepository;
import com.harmoni.pos.customer.application.port.out.CampaignRuleRepository;
import com.harmoni.pos.customer.application.port.out.MessagingPort;
import com.harmoni.pos.customer.application.port.out.VoucherRepository;
import com.harmoni.pos.customer.domain.exception.CampaignNotFoundException;
import com.harmoni.pos.customer.domain.exception.VoucherNotFoundException;
import com.harmoni.pos.customer.domain.model.Campaign;
import com.harmoni.pos.customer.domain.model.CampaignRule;
import com.harmoni.pos.customer.domain.model.CampaignRuleType;
import com.harmoni.pos.customer.domain.model.CampaignType;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.TransactionItem;
import com.harmoni.pos.customer.domain.model.Voucher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CampaignService implements CreateCampaignUseCase, CreateLoyaltyCampaignUseCase, ListLoyaltyCampaignsUseCase, CreateRetentionCampaignUseCase,
        ActivateCampaignUseCase, EvaluateCampaignsUseCase, IssueVoucherUseCase,
        RedeemVoucherUseCase, GetVouchersUseCase, ListCampaignsUseCase {

    private final CampaignRepository campaigns;
    private final CampaignRuleRepository rules;
    private final VoucherRepository vouchers;
    private final MessagingPort messaging;
    private final GetCustomerUseCase getCustomerUseCase;

    @Override
    public Campaign create(CreateCampaignCommand command) {
        Campaign campaign = campaigns.save(Campaign.create(command.code(), command.name(),
                command.type(), command.startAt(), command.endAt()));
        if (command.rules() != null) {
            command.rules().forEach(rule -> rules.insert(
                    CampaignRule.of(campaign.getId(), rule.getRuleType(), rule.getRuleValue())));
        }
        return campaign;
    }

    @Override
    public Campaign create(CreateLoyaltyCampaignCommand command) {
        if (command.threshold() <= 0) {
            throw new IllegalArgumentException("threshold must be positive");
        }
        // The dashboard may be used by an operator with no store brand; keep the
        // existing default brand rather than inserting a null into a legacy
        // NOT NULL column.
        int brandId = command.brandId() == null || command.brandId() < 1 ? 1 : command.brandId();
        Campaign campaign = campaigns.save(Campaign.create(command.code(), command.name(),
                CampaignType.VOUCHER, brandId, command.discountType(),
                command.discountValue(), command.startAt(), command.endAt()));
        rules.insert(CampaignRule.of(campaign.getId(),
                CampaignRuleType.PAID_TRANSACTION_COUNT, String.valueOf(command.threshold())));
        return campaign;
    }

    @Override
    public Campaign create(CreateRetentionCampaignCommand command) {
        if (command.brandId() == null || command.brandId() < 1) {
            throw new IllegalArgumentException("brandId is required and must be positive");
        }
        Campaign campaign = campaigns.save(Campaign.create(command.code(), command.name(),
                command.type(), command.brandId(), command.discountType(),
                command.discountValue(), command.startAt(), command.endAt()));
        return campaign;
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<Campaign> listByBrand(Integer brandId, int limit) {
        if (brandId == null || brandId < 1) {
            throw new IllegalArgumentException("brandId is required and must be positive");
        }
        return campaigns.findByBrand(brandId, limit);
    }

    @Override
    public List<LoyaltyCampaignResponse> listLoyalty(Integer brandId, int limit) {
        List<Campaign> source = brandId == null || brandId < 1
                ? campaigns.findAll(limit)
                : campaigns.findByBrand(brandId, limit);
        return source.stream()
                .filter(campaign -> campaign.getType() == CampaignType.VOUCHER)
                .map(campaign -> {
                    int threshold = rules.findByCampaignId(campaign.getId()).stream()
                            .filter(rule -> rule.getRuleType() == CampaignRuleType.PAID_TRANSACTION_COUNT)
                            .map(rule -> {
                                try {
                                    return Integer.parseInt(rule.getRuleValue());
                                } catch (NumberFormatException e) {
                                    return 0;
                                }
                            })
                            .findFirst().orElse(0);
                    return LoyaltyCampaignResponse.from(campaign, threshold);
                })
                .filter(row -> row.threshold() > 0)
                .toList();
    }

    @Override
    public Campaign activate(long campaignId) {
        Campaign campaign = campaigns.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
        return campaigns.save(campaign.activate());
    }

    @Override
    public Voucher issue(long campaignId, long customerId) {
        Campaign campaign = campaigns.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
        return issueVoucher(campaign, customerId);
    }

    @Override
    public List<Voucher> evaluateForTransaction(CustomerTransaction transaction, String segment) {
        Instant at = transaction.getPaidAt() == null ? Instant.now() : transaction.getPaidAt();
        List<Voucher> issued = new ArrayList<>();
        for (Campaign campaign : campaigns.findRunningAt(at)) {
            if (!matches(campaign, transaction, segment)) {
                continue;
            }
            issued.add(issueVoucher(campaign, transaction.getCustomerId()));
        }
        return issued;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voucher> byCustomer(long customerId) {
        return vouchers.findByCustomerId(customerId);
    }

    @Override
    public Voucher redeem(String code, int orderId) {
        Voucher voucher = vouchers.findByCode(code)
                .orElseThrow(() -> new VoucherNotFoundException(code));
        if (vouchers.existsRedemptionByOrderId(orderId)) {
            return voucher;
        }
        Voucher saved = vouchers.save(voucher.redeem(Instant.now()));
        vouchers.recordRedemption(saved.getId(), orderId);
        return saved;
    }

    private Voucher issueVoucher(Campaign campaign, long customerId) {
        Voucher voucher = vouchers.save(Voucher.issue(
                campaign.getCode() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT),
                campaign.getId(), customerId, campaign.getEndAt()));
        String phone = getCustomerUseCase.getCustomer(customerId).getPhone();
        if (phone != null && !phone.isBlank()) {
            messaging.send(phone, "Your Harmoni voucher code is " + voucher.getCode());
        }
        return voucher;
    }

    private boolean matches(Campaign campaign, CustomerTransaction transaction, String segment) {
        for (CampaignRule rule : rules.findByCampaignId(campaign.getId())) {
            switch (rule.getRuleType()) {
                case MIN_SPEND -> {
                    if (transaction.getTotalAmount() == null
                            || transaction.getTotalAmount().compareTo(new BigDecimal(rule.getRuleValue())) < 0) {
                        return false;
                    }
                }
                case SEGMENT -> {
                    if (!rule.getRuleValue().equalsIgnoreCase(segment == null ? "" : segment)) {
                        return false;
                    }
                }
                case CATEGORY -> {
                    Set<String> allowed = Arrays.stream(rule.getRuleValue().split(","))
                            .map(String::trim)
                            .collect(Collectors.toSet());
                    boolean hasCategory = transaction.getItems() != null && transaction.getItems().stream()
                            .map(TransactionItem::categoryId)
                            .filter(java.util.Objects::nonNull)
                            .anyMatch(id -> allowed.contains(String.valueOf(id)));
                    if (!hasCategory) {
                        return false;
                    }
                }
                case PAID_TRANSACTION_COUNT -> {
                    // A loyalty threshold campaign is issued by the loyalty reward
                    // service on the Nth paid order, not by the generic per-transaction
                    // campaign evaluator.
                    return false;
                }
            }
        }
        return true;
    }
}
