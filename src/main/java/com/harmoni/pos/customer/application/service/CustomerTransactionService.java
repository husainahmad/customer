package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.CustomerTransactionEventHandler;
import com.harmoni.pos.customer.application.port.in.CustomerTransactionPage;
import com.harmoni.pos.customer.application.port.in.CustomerTransactionResult;
import com.harmoni.pos.customer.application.port.in.GetCustomerTransactionsUseCase;
import com.harmoni.pos.customer.application.port.in.RecordCustomerTransactionCommand;
import com.harmoni.pos.customer.application.port.in.RecordCustomerTransactionUseCase;
import com.harmoni.pos.customer.application.port.out.CustomerTransactionRepository;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerTransactionService implements RecordCustomerTransactionUseCase, GetCustomerTransactionsUseCase {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private static final int MAX_PAGE_SIZE = 100;

    private final CustomerTransactionRepository repository;
    private final CustomerTransactionEventHandler eventHandler;
    private final LoyaltyRewardService loyaltyRewardService;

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
        loyaltyRewardService.recordPaidOrder(saved, command.brandId());
        loyaltyRewardService.redeemVoucher(command.voucherCode(), saved.getOrderId());
        return new CustomerTransactionResult(saved, true);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerTransactionPage history(long customerId, Long beforeId, Integer limit) {
        int size = limit == null || limit <= 0
                ? DEFAULT_PAGE_SIZE
                : Math.min(limit, MAX_PAGE_SIZE);

        // One extra row is fetched purely to learn whether another page exists.
        List<CustomerTransaction> fetched = repository.findByCustomerId(customerId, beforeId, size + 1);
        boolean hasMore = fetched.size() > size;
        List<CustomerTransaction> page = hasMore ? fetched.subList(0, size) : fetched;
        Long nextCursor = hasMore && !page.isEmpty()
                ? page.get(page.size() - 1).getId()
                : null;
        return new CustomerTransactionPage(page, nextCursor, hasMore);
    }
}
