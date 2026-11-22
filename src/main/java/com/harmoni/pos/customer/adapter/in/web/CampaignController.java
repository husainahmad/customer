package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.CampaignResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.CreateCampaignRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.IssueVoucherRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.RedeemVoucherRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.VoucherResponse;
import com.harmoni.pos.customer.application.port.in.ActivateCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.CreateCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.GetVouchersUseCase;
import com.harmoni.pos.customer.application.port.in.IssueVoucherUseCase;
import com.harmoni.pos.customer.application.port.in.RedeemVoucherUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/campaigns")
@RequiredArgsConstructor
@Tag(name = "Campaigns", description = "Campaigns, vouchers and WhatsApp delivery")
public class CampaignController {

    private final CreateCampaignUseCase createCampaignUseCase;
    private final ActivateCampaignUseCase activateCampaignUseCase;
    private final IssueVoucherUseCase issueVoucherUseCase;
    private final RedeemVoucherUseCase redeemVoucherUseCase;
    private final GetVouchersUseCase getVouchersUseCase;

    @Operation(summary = "Create a campaign")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse create(@Valid @RequestBody CreateCampaignRequest request) {
        return CampaignResponse.from(createCampaignUseCase.create(request.toCommand()));
    }

    @Operation(summary = "Activate a campaign")
    @PostMapping("/{campaignId}/activate")
    public CampaignResponse activate(@PathVariable long campaignId) {
        return CampaignResponse.from(activateCampaignUseCase.activate(campaignId));
    }

    @Operation(summary = "Issue a voucher to a customer")
    @PostMapping("/{campaignId}/vouchers")
    public VoucherResponse issue(@PathVariable long campaignId,
                                 @Valid @RequestBody IssueVoucherRequest request) {
        return VoucherResponse.from(issueVoucherUseCase.issue(campaignId, request.customerId()));
    }

    @Operation(summary = "Redeem a voucher")
    @PostMapping("/vouchers/{code}/redeem")
    public VoucherResponse redeem(@PathVariable String code,
                                  @Valid @RequestBody RedeemVoucherRequest request) {
        return VoucherResponse.from(redeemVoucherUseCase.redeem(code, request.orderId()));
    }

    @Operation(summary = "List a customer's vouchers")
    @GetMapping("/vouchers")
    public List<VoucherResponse> vouchers(@RequestParam long customerId) {
        return getVouchersUseCase.byCustomer(customerId).stream()
                .map(VoucherResponse::from)
                .toList();
    }
}
