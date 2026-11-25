package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.Customer;

public interface UpdateWhatsappConsentUseCase {

    Customer updateConsent(long customerId, boolean optIn);
}
