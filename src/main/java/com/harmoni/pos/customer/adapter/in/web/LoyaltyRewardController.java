package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyProgressResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyRewardResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.ReleaseRewardRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.ReserveRewardRequest;
import com.harmoni.pos.customer.application.service.LoyaltyRewardService;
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

/**
 * Internal loyalty endpoints used by the order service while checking out.
 */
@RestController
@RequestMapping("/internal/v1/loyalty")
@RequiredArgsConstructor
public class LoyaltyRewardController {

    private final LoyaltyRewardService loyaltyRewardService;

    @GetMapping("/rewards")
    public List<LoyaltyRewardResponse> rewards(@RequestParam long customerId,
                                              @RequestParam(required = false) Integer brandId) {
        return loyaltyRewardService.availableRewards(customerId, brandId).stream()
                .map(LoyaltyRewardResponse::from)
                .toList();
    }

    @PostMapping("/rewards/{code}/reserve")
    public LoyaltyRewardResponse reserve(@PathVariable String code,
                                        @Valid @RequestBody ReserveRewardRequest request) {
        return LoyaltyRewardResponse.from(
                loyaltyRewardService.reserve(request.customerId(), code, request.orderKey(), request.brandId()));
    }

    @PostMapping("/rewards/{code}/release")
    public void release(@PathVariable String code,
                        @Valid @RequestBody ReleaseRewardRequest request) {
        loyaltyRewardService.release(code, request.orderKey());
    }

    @GetMapping("/progress")
    public List<LoyaltyProgressResponse> progress(@RequestParam long customerId,
                                                  @RequestParam(required = false) Integer brandId) {
        return loyaltyRewardService.progress(customerId, brandId).stream()
                .map(LoyaltyProgressResponse::from)
                .toList();
    }
}
