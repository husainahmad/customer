package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.CustomerTransactionEventHandler;
import com.harmoni.pos.customer.application.port.in.CustomerTransactionResult;
import com.harmoni.pos.customer.application.port.in.RecordCustomerTransactionCommand;
import com.harmoni.pos.customer.application.port.in.RecordCustomerTransactionUseCase;
import com.harmoni.pos.customer.application.port.out.CustomerTransactionRepository;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerTransactionService implements RecordCustomerTransactionUseCase {

    private final CustomerTransactionRepository repository;
    private final CustomerTransactionEventHandler eventHandler;

    @Override
    @Transactional
    public CustomerTransactionResult record(RecordCustomerTransactionCommand command) {
        Optional<CustomerTransaction> existing = repository.findByOrderId(command.orderId());
        if (existing.isPresent()) {
            return new CustomerTransactionResult(existing.get(), false);
        }

        CustomerTransaction transaction = CustomerTransaction.newTransaction(
                command.orderId(), command.customerId(), command.storeId(),
                command.totalAmount(), command.paidAt(), command.items());
        CustomerTransaction saved;
        try {
            saved = repository.save(transaction);
        } catch (DuplicateKeyException e) {
            return new CustomerTransactionResult(
                    repository.findByOrderId(command.orderId()).orElseThrow(() -> e), false);
        }

        eventHandler.handle(saved);
        return new CustomerTransactionResult(saved, true);
    }
}
