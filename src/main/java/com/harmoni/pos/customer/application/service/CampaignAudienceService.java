package com.harmoni.pos.customer.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harmoni.pos.customer.application.port.in.BulkIssueResult;
import com.harmoni.pos.customer.application.port.in.GetCampaignPerformanceUseCase;
import com.harmoni.pos.customer.application.port.in.IssueAudienceCommand;
import com.harmoni.pos.customer.application.port.in.IssueVoucherUseCase;
import com.harmoni.pos.customer.application.port.in.IssueVouchersBulkUseCase;
import com.harmoni.pos.customer.application.port.in.PreviewAudienceCommand;
import com.harmoni.pos.customer.application.port.in.PreviewCampaignAudienceUseCase;
import com.harmoni.pos.customer.application.port.out.CampaignAudienceRepository;
import com.harmoni.pos.customer.application.port.out.CampaignRepository;
import com.harmoni.pos.customer.application.port.out.RetentionRepository;
import com.harmoni.pos.customer.application.port.out.VoucherRepository;
import com.harmoni.pos.customer.config.RetentionProperties;
import com.harmoni.pos.customer.domain.exception.CampaignNotFoundException;
import com.harmoni.pos.customer.domain.model.Campaign;
import com.harmoni.pos.customer.domain.model.CampaignAudience;
import com.harmoni.pos.customer.domain.model.CampaignPerformance;
import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;
import com.harmoni.pos.customer.domain.model.VoucherStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignAudienceService implements PreviewCampaignAudienceUseCase,
        IssueVouchersBulkUseCase, GetCampaignPerformanceUseCase {

    private final CampaignRepository campaigns;
    private final CampaignAudienceRepository audiences;
    private final RetentionRepository retention;
    private final VoucherRepository vouchers;
    private final IssueVoucherUseCase issueVoucher;
    private final RetentionProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public CampaignAudience preview(PreviewAudienceCommand command) {
        Campaign campaign = campaigns.findById(command.campaignId())
                .orElseThrow(() -> new CampaignNotFoundException(command.campaignId()));
        Integer brandId = resolveBrand(campaign, command.brandId());
        RetentionFilter filter = buildFilter(brandId, command.storeId(), command.segment(),
                command.inactiveDays(), command.minSpend(), command.page(), command.size());

        long count = retention.countRetentionCustomers(filter, true);
        BigDecimal rate = retention.redemptionRate(brandId,
                Instant.now().minus(Duration.ofDays(properties.getRedemptionWindowDays())));
        int expected = BigDecimal.valueOf(count).multiply(rate)
                .setScale(0, RoundingMode.HALF_UP).intValue();
        BigDecimal discount = campaign.getDiscountValue() == null
                ? BigDecimal.ZERO : campaign.getDiscountValue();
        BigDecimal exposure = discount.multiply(BigDecimal.valueOf(expected))
                .setScale(2, RoundingMode.HALF_UP);
        if (exposure.compareTo(properties.getMaxDiscountExposure()) > 0) {
            throw new IllegalArgumentException("discount exposure " + exposure
                    + " exceeds the allowed maximum " + properties.getMaxDiscountExposure());
        }

        CampaignAudience audience = new CampaignAudience(null, campaign.getId(), brandId,
                toJson(filter), (int) count, expected, exposure, CampaignAudience.PREVIEW,
                Instant.now());
        return audiences.save(audience);
    }

    @Override
    @Transactional
    public BulkIssueResult issue(IssueAudienceCommand command) {
        if (!Boolean.TRUE.equals(command.confirmed())) {
            throw new IllegalArgumentException("confirmed=true is required");
        }
        CampaignAudience audience = audiences.findById(command.audienceId()).orElseThrow(
                () -> new IllegalArgumentException("Audience not found: " + command.audienceId()));
        if (!audience.isApprovable()) {
            throw new IllegalArgumentException("Audience is not in PREVIEW status: "
                    + audience.getStatus());
        }
        Campaign campaign = campaigns.findById(audience.getCampaignId())
                .orElseThrow(() -> new CampaignNotFoundException(audience.getCampaignId()));
        resolveBrand(campaign, audience.getBrandId());

        RetentionFilter stored = fromJson(audience.getFilterJson());
        RetentionFilter batch = RetentionFilter.of(audience.getBrandId(), stored.storeId(),
                stored.segment(), stored.inactiveDays(), stored.minSpend(), 0,
                properties.getBulkBatchLimit());
        List<RetentionCustomer> customers = retention.retentionCustomers(batch, true);

        Instant frequencyCutoff = Instant.now().minus(Duration.ofDays(properties.getFrequencyDays()));
        int issued = 0;
        int skipped = 0;
        for (RetentionCustomer customer : customers) {
            if (vouchers.countRecentByCustomer(customer.customerId(), frequencyCutoff) > 0) {
                skipped++;
                continue;
            }
            issueVoucher.issue(campaign.getId(), customer.customerId());
            issued++;
        }
        audiences.approve(audience.getId(), command.approvedBy());
        CampaignAudience issuedAudience = audiences.markIssued(audience.getId());
        return new BulkIssueResult(issuedAudience.getId(), issued, skipped, issuedAudience.getStatus());
    }

    @Override
    @Transactional(readOnly = true)
    public CampaignPerformance performance(long campaignId) {
        Campaign campaign = campaigns.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
        long issued = vouchers.countByCampaign(campaign.getId());
        long redeemed = vouchers.countByCampaignAndStatus(campaign.getId(),
                VoucherStatus.REDEEMED.name());
        BigDecimal revenue = vouchers.revenueByCampaign(campaign.getId());
        double rate = issued == 0 ? 0 : (double) redeemed / issued;
        long reactivated = vouchers.countRedeemedCustomers(campaign.getId());
        return new CampaignPerformance(campaign.getId(), issued, redeemed, rate, revenue, reactivated);
    }

    private Integer resolveBrand(Campaign campaign, Integer requestedBrand) {
        Integer brand = requestedBrand != null ? requestedBrand : campaign.getBrandId();
        if (brand == null || brand < 1) {
            throw new IllegalArgumentException("brandId is required");
        }
        if (campaign.getBrandId() != null && !campaign.getBrandId().equals(brand)) {
            throw new IllegalArgumentException("campaign is outside caller brand scope");
        }
        return brand;
    }

    private RetentionFilter buildFilter(Integer brandId, Integer storeId, String segment,
                                        Integer inactiveDays, BigDecimal minSpend,
                                        int page, int size) {
        String normalized = segment == null || segment.isBlank()
                ? null : segment.trim().toUpperCase();
        Integer window = inactiveDays;
        if (window == null && normalized == null) {
            window = properties.getAtRiskDays();
        }
        return RetentionFilter.of(brandId, storeId, normalized, window, minSpend, page, size);
    }

    private String toJson(RetentionFilter filter) {
        try {
            return objectMapper.writeValueAsString(filter);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize audience filter", e);
        }
    }

    private RetentionFilter fromJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalStateException("Audience filter is missing");
        }
        try {
            return objectMapper.readValue(json, RetentionFilter.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not read audience filter", e);
        }
    }
}
