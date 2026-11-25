package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Campaign;

import java.util.List;

public interface ListCampaignsUseCase {

    List<Campaign> listByBrand(Integer brandId, int limit);
}
