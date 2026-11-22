package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.CreateCampaignCommand;
import com.harmoni.pos.customer.application.port.in.GetCustomerUseCase;
import com.harmoni.pos.customer.application.port.out.CampaignRepository;
import com.harmoni.pos.customer.application.port.out.CampaignRuleRepository;
import com.harmoni.pos.customer.application.port.out.MessagingPort;
import com.harmoni.pos.customer.application.port.out.VoucherRepository;
import com.harmoni.pos.customer.domain.exception.VoucherNotFoundException;
import com.harmoni.pos.customer.domain.model.Campaign;
import com.harmoni.pos.customer.domain.model.CampaignRule;
import com.harmoni.pos.customer.domain.model.CampaignRuleType;
import com.harmoni.pos.customer.domain.model.CampaignStatus;
import com.harmoni.pos.customer.domain.model.CampaignType;
import com.harmoni.pos.customer.domain.model.Customer;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.Voucher;
import com.harmoni.pos.customer.domain.model.VoucherStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampaignServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-21T04:00:00Z");

    @Mock
    private CampaignRepository campaigns;

    @Mock
    private CampaignRuleRepository rules;

    @Mock
    private VoucherRepository vouchers;

    @Mock
    private MessagingPort messaging;

    @Mock
    private GetCustomerUseCase getCustomerUseCase;

    @InjectMocks
    private CampaignService service;

    private static Campaign campaign() {
        return new Campaign(1L, "WELCOME", "Welcome offer", CampaignType.VOUCHER,
                CampaignStatus.ACTIVE, null, Instant.parse("2026-12-31T00:00:00Z"));
    }

    private static CustomerTransaction transaction() {
        return new CustomerTransaction(1L, 41, 7L, 2, new BigDecimal("2500"),
                Instant.parse("2026-11-21T04:00:00Z"), List.of(), Instant.now());
    }

    @Test
    void create_savesCampaignAndRules() {
        Campaign draft = Campaign.create("WELCOME", "Welcome offer", CampaignType.VOUCHER, null, null);
        when(campaigns.save(any(Campaign.class))).thenReturn(campaign());
        CampaignRule rule = CampaignRule.of(null, CampaignRuleType.MIN_SPEND, "1000");

        Campaign created = service.create(new CreateCampaignCommand(
                "WELCOME", "Welcome offer", CampaignType.VOUCHER, null, null, List.of(rule)));

        assertThat(created.getId()).isEqualTo(1L);
        verify(rules).insert(any(CampaignRule.class));
    }

    @Test
    void activate_savesActiveCampaign() {
        Campaign draft = new Campaign(1L, "WELCOME", "Welcome", CampaignType.VOUCHER,
                CampaignStatus.DRAFT, null, null);
        when(campaigns.findById(1L)).thenReturn(Optional.of(draft));
        when(campaigns.save(any(Campaign.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Campaign activated = service.activate(1L);

        assertThat(activated.getStatus()).isEqualTo(CampaignStatus.ACTIVE);
    }

    @Test
    void evaluateForTransaction_whenRuleMatches_issuesVoucherAndSendsWhatsApp() {
        when(campaigns.findRunningAt(any(Instant.class))).thenReturn(List.of(campaign()));
        when(rules.findByCampaignId(1L)).thenReturn(List.of(
                CampaignRule.of(1L, CampaignRuleType.MIN_SPEND, "1000")));
        when(vouchers.save(any(Voucher.class))).thenReturn(new Voucher(5L, "WELCOME-ABC12345", 1L,
                7L, VoucherStatus.ACTIVE, null, null));
        when(getCustomerUseCase.getCustomer(7L))
                .thenReturn(Customer.create("Ahmad", "08123456789", "a@example.com", 1));

        List<Voucher> issued = service.evaluateForTransaction(transaction(), "LOYAL");

        assertThat(issued).hasSize(1);
        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        verify(messaging).send(org.mockito.ArgumentMatchers.eq("08123456789"), message.capture());
        assertThat(message.getValue()).contains("WELCOME-ABC12345");
    }

    @Test
    void evaluateForTransaction_whenRuleFails_issuesNothing() {
        when(campaigns.findRunningAt(any(Instant.class))).thenReturn(List.of(campaign()));
        when(rules.findByCampaignId(1L)).thenReturn(List.of(
                CampaignRule.of(1L, CampaignRuleType.MIN_SPEND, "10000")));

        assertThat(service.evaluateForTransaction(transaction(), "LOYAL")).isEmpty();
        verify(vouchers, never()).save(any());
        verify(messaging, never()).send(any(), any());
    }

    @Test
    void redeem_recordsRedemptionForOrder() {
        Voucher active = Voucher.issue("WELCOME-ABC12345", 1L, 7L, null);
        when(vouchers.findByCode("WELCOME-ABC12345")).thenReturn(Optional.of(active));
        when(vouchers.existsRedemptionByOrderId(41)).thenReturn(false);
        when(vouchers.save(any(Voucher.class))).thenReturn(new Voucher(5L, "WELCOME-ABC12345", 1L,
                7L, VoucherStatus.REDEEMED, null, NOW));

        Voucher redeemed = service.redeem("WELCOME-ABC12345", 41);

        assertThat(redeemed.getStatus()).isEqualTo(VoucherStatus.REDEEMED);
        verify(vouchers).recordRedemption(redeemed.getId(), 41);
    }

    @Test
    void redeem_whenOrderAlreadyRedeemed_returnsOriginalWithoutSaving() {
        Voucher active = Voucher.issue("WELCOME-ABC12345", 1L, 7L, null);
        when(vouchers.findByCode("WELCOME-ABC12345")).thenReturn(Optional.of(active));
        when(vouchers.existsRedemptionByOrderId(41)).thenReturn(true);

        Voucher result = service.redeem("WELCOME-ABC12345", 41);

        assertThat(result).isEqualTo(active);
        verify(vouchers, never()).save(any());
    }

    @Test
    void redeem_unknownVoucher_throws() {
        when(vouchers.findByCode("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.redeem("missing", 41))
                .isInstanceOf(VoucherNotFoundException.class);
    }
}
