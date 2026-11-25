package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.RetentionCustomer;
import com.harmoni.pos.customer.domain.model.RetentionFilter;

public interface ListRetentionCustomersUseCase {

    PageResult<RetentionCustomer> customers(RetentionFilter filter, boolean optInOnly);
}
