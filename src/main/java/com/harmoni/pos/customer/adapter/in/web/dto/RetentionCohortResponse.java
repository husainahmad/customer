package com.harmoni.pos.customer.adapter.in.web.dto;

import com.harmoni.pos.customer.domain.model.RetentionCohort;

public record RetentionCohortResponse(String cohortMonth, long customers, long retained,
                                      double retentionRate) {

    public static RetentionCohortResponse from(RetentionCohort c) {
        return new RetentionCohortResponse(c.cohortMonth(), c.customers(), c.retained(),
                c.retentionRate());
    }
}
