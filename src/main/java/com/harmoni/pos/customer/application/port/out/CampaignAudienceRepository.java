package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.CampaignAudience;

import java.util.Optional;

public interface CampaignAudienceRepository {

    CampaignAudience save(CampaignAudience audience);

    Optional<CampaignAudience> findById(long id);

    CampaignAudience approve(long id, String approvedBy);

    CampaignAudience markIssued(long id);
}
