package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.application.port.in.ActivateCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.CreateCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.CreateLoyaltyCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.ListLoyaltyCampaignsUseCase;
import com.harmoni.pos.customer.application.port.in.CreateRetentionCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.GetCampaignPerformanceUseCase;
import com.harmoni.pos.customer.application.port.in.ListCampaignsUseCase;
import com.harmoni.pos.customer.application.port.in.IssueVouchersBulkUseCase;
import com.harmoni.pos.customer.application.port.in.PreviewCampaignAudienceUseCase;
import com.harmoni.pos.customer.application.port.in.GetVouchersUseCase;
import com.harmoni.pos.customer.application.port.in.IssueVoucherUseCase;
import com.harmoni.pos.customer.application.port.in.RedeemVoucherUseCase;
import com.harmoni.pos.customer.domain.model.Campaign;
import com.harmoni.pos.customer.domain.model.CampaignStatus;
import com.harmoni.pos.customer.domain.model.CampaignType;
import com.harmoni.pos.customer.domain.model.Voucher;
import com.harmoni.pos.customer.domain.model.VoucherStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CampaignController.class)
class CampaignControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateCampaignUseCase createCampaignUseCase;

    @MockitoBean
    private CreateLoyaltyCampaignUseCase createLoyaltyCampaignUseCase;

    @MockitoBean
    private ListLoyaltyCampaignsUseCase listLoyaltyCampaignsUseCase;

    @MockitoBean
    private ActivateCampaignUseCase activateCampaignUseCase;

    @MockitoBean
    private IssueVoucherUseCase issueVoucherUseCase;

    @MockitoBean
    private RedeemVoucherUseCase redeemVoucherUseCase;

    @MockitoBean
    private GetVouchersUseCase getVouchersUseCase;

    @MockitoBean
    private CreateRetentionCampaignUseCase createRetentionCampaignUseCase;

    @MockitoBean
    private PreviewCampaignAudienceUseCase previewCampaignAudienceUseCase;

    @MockitoBean
    private IssueVouchersBulkUseCase issueVouchersBulkUseCase;

    @MockitoBean
    private GetCampaignPerformanceUseCase getCampaignPerformanceUseCase;

    @MockitoBean
    private ListCampaignsUseCase listCampaignsUseCase;

    private static Campaign campaign(CampaignStatus status) {
        return new Campaign(1L, "WELCOME", "Welcome offer", CampaignType.VOUCHER, status, null, null);
    }

    private static Voucher voucher() {
        return new Voucher(5L, "WELCOME-ABC12345", 1L, 7L, VoucherStatus.ACTIVE, null, null);
    }

    @Test
    void create_returns201DraftCampaign() throws Exception {
        when(createCampaignUseCase.create(any())).thenReturn(campaign(CampaignStatus.DRAFT));

        mockMvc.perform(post("/api/v1/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"WELCOME\",\"name\":\"Welcome offer\",\"type\":\"VOUCHER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("WELCOME"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void activate_returnsActiveCampaign() throws Exception {
        when(activateCampaignUseCase.activate(1L)).thenReturn(campaign(CampaignStatus.ACTIVE));

        mockMvc.perform(post("/api/v1/campaigns/1/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void issue_returnsVoucher() throws Exception {
        when(issueVoucherUseCase.issue(anyLong(), anyLong())).thenReturn(voucher());

        mockMvc.perform(post("/api/v1/campaigns/1/vouchers")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"customerId\":7}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("WELCOME-ABC12345"));
    }

    @Test
    void redeem_returnsRedeemedVoucher() throws Exception {
        when(redeemVoucherUseCase.redeem(anyString(), anyInt())).thenReturn(new Voucher(5L, "WELCOME-ABC12345",
                1L, 7L, VoucherStatus.REDEEMED, null, null));

        mockMvc.perform(post("/api/v1/campaigns/vouchers/WELCOME-ABC12345/redeem")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"orderId\":41}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REDEEMED"));
    }

    @Test
    void redeem_missingOrderId_returnsValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/campaigns/vouchers/WELCOME-ABC12345/redeem")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void vouchers_returnsCustomerVouchers() throws Exception {
        when(getVouchersUseCase.byCustomer(7L)).thenReturn(List.of(voucher()));

        mockMvc.perform(get("/api/v1/campaigns/vouchers").param("customerId", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("WELCOME-ABC12345"));
    }
}
