package com.harmoni.pos.customer.adapter.in.web;

import com.harmoni.pos.customer.adapter.in.web.dto.BulkIssueResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.CampaignAudienceResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.CampaignPerformanceResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.CampaignResponse;
import com.harmoni.pos.customer.application.port.in.ListCampaignsUseCase;
import com.harmoni.pos.customer.adapter.in.web.dto.CreateRetentionCampaignRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.IssueAudienceRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.PreviewAudienceRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.CreateCampaignRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.CreateLoyaltyCampaignRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyCampaignResponse;
import com.harmoni.pos.customer.adapter.in.web.dto.IssueVoucherRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.RedeemVoucherRequest;
import com.harmoni.pos.customer.adapter.in.web.dto.VoucherResponse;
import com.harmoni.pos.customer.application.port.in.ActivateCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.CreateCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.CreateLoyaltyCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.ListLoyaltyCampaignsUseCase;
import com.harmoni.pos.customer.application.port.in.CreateRetentionCampaignUseCase;
import com.harmoni.pos.customer.application.port.in.GetCampaignPerformanceUseCase;
import com.harmoni.pos.customer.application.port.in.IssueAudienceCommand;
import com.harmoni.pos.customer.application.port.in.IssueVouchersBulkUseCase;
import com.harmoni.pos.customer.application.port.in.PreviewAudienceCommand;
import com.harmoni.pos.customer.application.port.in.PreviewCampaignAudienceUseCase;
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
import org.springframework.web.bind.annotation.RequestHeader;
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
    private final CreateLoyaltyCampaignUseCase createLoyaltyCampaignUseCase;
    private final ListLoyaltyCampaignsUseCase listLoyaltyCampaignsUseCase;
    private final ActivateCampaignUseCase activateCampaignUseCase;
    private final IssueVoucherUseCase issueVoucherUseCase;
    private final RedeemVoucherUseCase redeemVoucherUseCase;
    private final GetVouchersUseCase getVouchersUseCase;
    private final CreateRetentionCampaignUseCase createRetentionCampaignUseCase;
    private final PreviewCampaignAudienceUseCase previewCampaignAudienceUseCase;
    private final IssueVouchersBulkUseCase issueVouchersBulkUseCase;
    private final GetCampaignPerformanceUseCase getCampaignPerformanceUseCase;
    private final ListCampaignsUseCase listCampaignsUseCase;

    @Operation(summary = "Create a campaign")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse create(@Valid @RequestBody CreateCampaignRequest request) {
        return CampaignResponse.from(createCampaignUseCase.create(request.toCommand()));
    }

    @Operation(summary = "List campaigns for a brand")
    @GetMapping
    public List<CampaignResponse> list(@RequestParam Integer brandId,
                                       @RequestParam(defaultValue = "50") int limit) {
        return listCampaignsUseCase.listByBrand(brandId, limit).stream()
                .map(CampaignResponse::from)
                .toList();
    }

    @Operation(summary = "List recurring paid-order loyalty campaigns")
    @GetMapping("/loyalty")
    public List<LoyaltyCampaignResponse> listLoyalty(@RequestParam(required = false) Integer brandId,
                                                      @RequestParam(defaultValue = "50") int limit) {
        return listLoyaltyCampaignsUseCase.listLoyalty(brandId, limit);
    }

    @Operation(summary = "Create a recurring paid-order loyalty campaign")
    @PostMapping("/loyalty")
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse createLoyalty(@Valid @RequestBody CreateLoyaltyCampaignRequest request) {
        return CampaignResponse.from(createLoyaltyCampaignUseCase.create(request.toCommand()));
    }

    @Operation(summary = "Create a brand-scoped retention campaign")
    @PostMapping("/retention")
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse createRetention(@Valid @RequestBody CreateRetentionCampaignRequest request) {
        return CampaignResponse.from(createRetentionCampaignUseCase.create(request.toCommand()));
    }

    @Operation(summary = "Preview a retention campaign audience")
    @PostMapping("/audience/preview")
    public CampaignAudienceResponse previewAudience(
            @Valid @RequestBody PreviewAudienceRequest request,
            @RequestHeader(value = "X-Username", required = false) String username) {
        int page = request.page() == null ? 0 : request.page();
        int size = request.size() == null ? 30 : request.size();
        PreviewAudienceCommand command = new PreviewAudienceCommand(request.campaignId(),
                request.brandId(), request.storeId(), request.segment(), request.inactiveDays(),
                request.minSpend(), page, size, username);
        return CampaignAudienceResponse.from(previewCampaignAudienceUseCase.preview(command));
    }

    @Operation(summary = "Issue a previewed audience after explicit approval")
    @PostMapping("/audience/{audienceId}/issue")
    public BulkIssueResponse issueAudience(
            @PathVariable long audienceId,
            @Valid @RequestBody IssueAudienceRequest request,
            @RequestHeader(value = "X-Username", required = false) String username) {
        return BulkIssueResponse.from(issueVouchersBulkUseCase.issue(
                new IssueAudienceCommand(audienceId, request.confirmed(), username)));
    }

    @Operation(summary = "Campaign performance: issued, redeemed, revenue, reactivations")
    @GetMapping("/{campaignId}/performance")
    public CampaignPerformanceResponse performance(@PathVariable long campaignId) {
        return CampaignPerformanceResponse.from(getCampaignPerformanceUseCase.performance(campaignId));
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
