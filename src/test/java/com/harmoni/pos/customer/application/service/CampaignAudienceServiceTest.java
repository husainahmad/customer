package com.harmoni.pos.customer.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.harmoni.pos.customer.application.port.in.BulkIssueResult;
import com.harmoni.pos.customer.application.port.in.IssueAudienceCommand;
import com.harmoni.pos.customer.application.port.in.IssueVoucherUseCase;
import com.harmoni.pos.customer.application.port.in.PreviewAudienceCommand;
import com.harmoni.pos.customer.application.port.out.CampaignAudienceRepository;
import com.harmoni.pos.customer.application.port.out.CampaignRepository;
import com.harmoni.pos.customer.application.port.out.RetentionRepository;
import com.harmoni.pos.customer.application.port.out.VoucherRepository;
import com.harmoni.pos.customer.config.RetentionProperties;
import com.harmoni.pos.customer.domain.model.Campaign;
import com.harmoni.pos.customer.domain.model.CampaignAudience;
import com.harmoni.pos.customer.domain.model.CampaignStatus;
import com.harmoni.pos.customer.domain.model.CampaignType;
import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CampaignAudienceServiceTest {

    private final CampaignRepository campaigns = mock(CampaignRepository.class);
    private final CampaignAudienceRepository audiences = mock(CampaignAudienceRepository.class);
    private final RetentionRepository retention = mock(RetentionRepository.class);
    private final VoucherRepository vouchers = mock(VoucherRepository.class);
    private final IssueVoucherUseCase issueVoucher = mock(IssueVoucherUseCase.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final RetentionProperties properties = new RetentionProperties();

    private CampaignAudienceService service() {
        return new CampaignAudienceService(campaigns, audiences, retention, vouchers,
                issueVoucher, properties, mapper);
    }

    private static Campaign campaign(int brandId, String discount) {
        return new Campaign(1L, "RETENTION", "Win-back", CampaignType.VOUCHER,
                CampaignStatus.DRAFT, brandId, "FIXED", new BigDecimal(discount), null, null);
    }

    @Test
    void previewComputesExpectedRedemptionsAndExposure() {
        when(campaigns.findById(1L)).thenReturn(Optional.of(campaign(1, "10000")));
        when(retention.countRetentionCustomers(any(), eq(true))).thenReturn(100L);
        when(retention.redemptionRate(eq(1), any())).thenReturn(new BigDecimal("0.2"));
        when(audiences.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CampaignAudience audience = service().preview(new PreviewAudienceCommand(1L, 1, null,
                "AT_RISK", 30, null, 0, 30, "owner"));

        assertThat(audience.getAudienceSize()).isEqualTo(100);
        assertThat(audience.getExpectedRedemptions()).isEqualTo(20);
        assertThat(audience.getDiscountExposure()).isEqualByComparingTo("200000");
        assertThat(audience.getStatus()).isEqualTo(CampaignAudience.PREVIEW);
    }

    @Test
    void previewRejectsExposureAboveCap() {
        properties.setMaxDiscountExposure(new BigDecimal("1000"));
        when(campaigns.findById(1L)).thenReturn(Optional.of(campaign(1, "10000")));
        when(retention.countRetentionCustomers(any(), eq(true))).thenReturn(100L);
        when(retention.redemptionRate(eq(1), any())).thenReturn(new BigDecimal("0.2"));

        assertThatThrownBy(() -> service().preview(new PreviewAudienceCommand(1L, 1, null,
                "AT_RISK", 30, null, 0, 30, "owner")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exposure");
    }

    @Test
    void previewRejectsCrossBrandCampaign() {
        when(campaigns.findById(1L)).thenReturn(Optional.of(campaign(2, "10000")));

        assertThatThrownBy(() -> service().preview(new PreviewAudienceCommand(1L, 1, null,
                "AT_RISK", 30, null, 0, 30, "owner")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("brand");
    }

    @Test
    void issueRequiresConfirmationBeforeAnyWork() {
        assertThatThrownBy(() -> service().issue(new IssueAudienceCommand(1L, false, "owner")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("confirmed");
        verify(issueVoucher, never()).issue(any(Long.class), any(Long.class));
    }

    @Test
    void issueSkipsCustomersInsideFrequencyWindow() throws Exception {
        String filterJson = mapper.writeValueAsString(
                RetentionFilter.of(1, null, "AT_RISK", 30, null, 0, 30));
        CampaignAudience audience = new CampaignAudience(9L, 1L, 1, filterJson, 2, 0,
                BigDecimal.ZERO, CampaignAudience.PREVIEW, Instant.now());
        when(audiences.findById(9L)).thenReturn(Optional.of(audience));
        when(campaigns.findById(1L)).thenReturn(Optional.of(campaign(1, "10000")));
        when(retention.retentionCustomers(any(), eq(true))).thenReturn(List.of(
                new RetentionCustomer(5L, 1, "AT_RISK", Instant.now(), 2, BigDecimal.TEN,
                        BigDecimal.ONE, BigDecimal.ZERO, 40),
                new RetentionCustomer(6L, 1, "AT_RISK", Instant.now(), 2, BigDecimal.TEN,
                        BigDecimal.ONE, BigDecimal.ZERO, 45)));
        when(vouchers.countRecentByCustomer(eq(5L), any())).thenReturn(0L);
        when(vouchers.countRecentByCustomer(eq(6L), any())).thenReturn(1L);
        when(audiences.approve(eq(9L), eq("owner"))).thenReturn(audience);
        when(audiences.markIssued(9L)).thenReturn(new CampaignAudience(9L, 1L, 1, filterJson, 2, 0,
                BigDecimal.ZERO, CampaignAudience.ISSUED, Instant.now()));

        BulkIssueResult result = service().issue(new IssueAudienceCommand(9L, true, "owner"));

        assertThat(result.issued()).isEqualTo(1);
        assertThat(result.skipped()).isEqualTo(1);
        assertThat(result.status()).isEqualTo(CampaignAudience.ISSUED);
        verify(issueVoucher).issue(1L, 5L);
        verify(issueVoucher, never()).issue(1L, 6L);
    }
}
