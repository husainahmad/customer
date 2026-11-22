package com.harmoni.pos.customer.application.port.out;

import com.harmoni.pos.customer.domain.model.Visit;

public interface VisitRepository {

    void insert(Visit visit);

    boolean existsByVisitToken(String visitToken);
}
