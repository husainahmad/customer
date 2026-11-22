package com.harmoni.pos.customer.application.port.in;

import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.Voucher;

import java.util.List;

public interface EvaluateCampaignsUseCase {

    List<Voucher> evaluateForTransaction(CustomerTransaction transaction, String segment);
}
