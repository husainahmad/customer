package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyAccountResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyProgressResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyRewardResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyTransactionResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.RedeemPointsRequest;
import com.harmoni.pos.customer.application.port.in.GetLoyaltyAccountUseCase;
import com.harmoni.pos.customer.application.port.in.GetLoyaltyHistoryUseCase;
import com.harmoni.pos.customer.application.port.in.RedeemPointsUseCase;
import com.harmoni.pos.customer.application.service.LoyaltyRewardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/growth/loyalty")
@RequiredArgsConstructor
@Tag(name = "Loyalty", description = "Loyalty accounts, points and transaction history")
public class LoyaltyController {

    private final GetLoyaltyAccountUseCase getLoyaltyAccountUseCase;
    private final GetLoyaltyHistoryUseCase getLoyaltyHistoryUseCase;
    private final RedeemPointsUseCase redeemPointsUseCase;
    private final LoyaltyRewardService loyaltyRewardService;

    @Operation(summary = "Get a loyalty account")
    @GetMapping("/{customerId}")
    public LoyaltyAccountResponse get(@PathVariable long customerId) {
        return LoyaltyAccountResponse.from(getLoyaltyAccountUseCase.getAccount(customerId));
    }

    @Operation(summary = "List loyalty point transactions")
    @GetMapping("/{customerId}/history")
    public List<LoyaltyTransactionResponse> history(@PathVariable long customerId) {
        return getLoyaltyHistoryUseCase.history(customerId).stream()
                .map(LoyaltyTransactionResponse::from)
                .toList();
    }

    @Operation(summary = "List a customer's available loyalty vouchers")
    @GetMapping("/{customerId}/rewards")
    public List<LoyaltyRewardResponse> rewards(@PathVariable long customerId,
                                              @RequestParam(required = false) Integer brandId) {
        return loyaltyRewardService.availableRewards(customerId, brandId).stream()
                .map(LoyaltyRewardResponse::from)
                .toList();
    }

    @Operation(summary = "Show a customer's loyalty progress")
    @GetMapping("/{customerId}/progress")
    public List<LoyaltyProgressResponse> progress(@PathVariable long customerId,
                                                  @RequestParam(required = false) Integer brandId) {
        return loyaltyRewardService.progress(customerId, brandId).stream()
                .map(LoyaltyProgressResponse::from)
                .toList();
    }

    @Operation(summary = "Redeem points")
    @PostMapping("/{customerId}/redeem")
    public LoyaltyAccountResponse redeem(@PathVariable long customerId,
                                         @Valid @RequestBody RedeemPointsRequest request) {
        return LoyaltyAccountResponse.from(redeemPointsUseCase.redeem(customerId, request.points()));
    }
}
