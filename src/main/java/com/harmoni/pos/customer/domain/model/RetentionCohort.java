package com.harmoni.pos.customer.domain.model;

public record RetentionCohort(String cohortMonth, long customers, long retained,
                              double retentionRate) {
}
