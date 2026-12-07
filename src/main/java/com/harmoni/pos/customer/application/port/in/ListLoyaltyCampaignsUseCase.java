package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.adapter.in.web.dto.LoyaltyCampaignResponse;

import java.util.List;

public interface ListLoyaltyCampaignsUseCase {

    List<LoyaltyCampaignResponse> listLoyalty(Integer brandId, int limit);
}
