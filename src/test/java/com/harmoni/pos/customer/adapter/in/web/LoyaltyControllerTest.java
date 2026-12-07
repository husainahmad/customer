package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.application.port.in.GetLoyaltyAccountUseCase;
import com.harmoni.pos.customer.application.service.LoyaltyRewardService;
import com.harmoni.pos.customer.application.port.in.GetLoyaltyHistoryUseCase;
import com.harmoni.pos.customer.application.port.in.RedeemPointsUseCase;
import com.harmoni.pos.customer.domain.model.LoyaltyAccount;
import com.harmoni.pos.customer.domain.model.LoyaltyTransaction;
import com.harmoni.pos.customer.domain.model.LoyaltyTransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoyaltyController.class)
class LoyaltyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetLoyaltyAccountUseCase getLoyaltyAccountUseCase;

    @MockitoBean
    private GetLoyaltyHistoryUseCase getLoyaltyHistoryUseCase;

    @MockitoBean
    private RedeemPointsUseCase redeemPointsUseCase;

    @MockitoBean
    private LoyaltyRewardService loyaltyRewardService;

    @Test
    void get_returnsAccountWithTier() throws Exception {
        when(getLoyaltyAccountUseCase.getAccount(7L)).thenReturn(new LoyaltyAccount(1L, 7L, 120, 620));

        mockMvc.perform(get("/api/v1/growth/loyalty/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsBalance").value(120))
                .andExpect(jsonPath("$.tier").value("SILVER"));
    }

    @Test
    void history_returnsTransactions() throws Exception {
        when(getLoyaltyHistoryUseCase.history(7L)).thenReturn(List.of(
                new LoyaltyTransaction(3L, 1L, LoyaltyTransactionType.EARN, 2, 41, Instant.now())));

        mockMvc.perform(get("/api/v1/growth/loyalty/7/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("EARN"))
                .andExpect(jsonPath("$[0].orderId").value(41));
    }

    @Test
    void redeem_validRequest_returnsUpdatedAccount() throws Exception {
        when(redeemPointsUseCase.redeem(eq(7L), anyInt())).thenReturn(new LoyaltyAccount(1L, 7L, 20, 620));

        mockMvc.perform(post("/api/v1/growth/loyalty/7/redeem")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"points\":100}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsBalance").value(20));
    }

    @Test
    void redeem_zeroPoints_returnsValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/growth/loyalty/7/redeem")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"points\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void get_whenMissing_returns404() throws Exception {
        when(getLoyaltyAccountUseCase.getAccount(7L))
                .thenThrow(new com.harmoni.pos.customer.domain.exception.LoyaltyAccountNotFoundException(7L));

        mockMvc.perform(get("/api/v1/growth/loyalty/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LOYALTY_ACCOUNT_NOT_FOUND"));
    }
}
