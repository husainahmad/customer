package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.Campaign;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CampaignRepository {

    Campaign save(Campaign campaign);

    Optional<Campaign> findById(long id);

    List<Campaign> findRunningAt(Instant instant);

    List<Campaign> findByBrand(Integer brandId, int limit);

    List<Campaign> findAll(int limit);
}
