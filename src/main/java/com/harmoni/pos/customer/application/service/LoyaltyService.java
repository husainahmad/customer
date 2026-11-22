package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.GetLoyaltyAccountUseCase;
import com.harmoni.pos.customer.application.port.in.GetLoyaltyHistoryUseCase;
import com.harmoni.pos.customer.application.port.in.RedeemPointsUseCase;
import com.harmoni.pos.customer.application.port.out.LoyaltyAccountRepository;
import com.harmoni.pos.customer.application.port.out.LoyaltyTransactionRepository;
import com.harmoni.pos.customer.domain.exception.LoyaltyAccountNotFoundException;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.LoyaltyAccount;
import com.harmoni.pos.customer.domain.model.LoyaltyTransaction;
import com.harmoni.pos.customer.domain.model.LoyaltyTransactionType;
import com.harmoni.pos.customer.domain.model.LoyaltyTier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LoyaltyService implements GetLoyaltyAccountUseCase, RedeemPointsUseCase, GetLoyaltyHistoryUseCase {

    private static final BigDecimal AMOUNT_PER_POINT = BigDecimal.valueOf(1000);

    private final LoyaltyAccountRepository accounts;
    private final LoyaltyTransactionRepository transactions;

    @Override
    @Transactional(readOnly = true)
    public Optional<LoyaltyAccount> findAccount(long customerId) {
        return accounts.findByCustomerId(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public LoyaltyAccount getAccount(long customerId) {
        return findAccount(customerId).orElseThrow(() -> new LoyaltyAccountNotFoundException(customerId));
    }

    @Override
    public LoyaltyAccount redeem(long customerId, int points) {
        LoyaltyAccount account = getAccount(customerId);
        account.redeem(points);
        LoyaltyAccount saved = accounts.save(account);
        transactions.insert(LoyaltyTransaction.redeem(saved.getId(), points));
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoyaltyTransaction> history(long customerId) {
        return transactions.findByAccountIdOrderByCreatedAtDesc(getAccount(customerId).getId());
    }

    public void earnForOrder(CustomerTransaction transaction) {
        Long customerId = transaction.getCustomerId();
        if (customerId == null
                || transactions.existsByOrderIdAndType(transaction.getOrderId(), LoyaltyTransactionType.EARN)) {
            return;
        }

        LoyaltyAccount account = accounts.findByCustomerId(customerId)
                .orElseGet(() -> accounts.save(LoyaltyAccount.forCustomer(customerId)));
        int points = pointsFor(transaction.getTotalAmount(), account.tier());
        if (points <= 0) {
            return;
        }
        account.earn(points);
        LoyaltyAccount saved = accounts.save(account);
        transactions.insert(LoyaltyTransaction.earn(saved.getId(), points, transaction.getOrderId()));
    }

    private int pointsFor(BigDecimal amount, LoyaltyTier tier) {
        if (amount == null || amount.signum() <= 0) {
            return 0;
        }
        return amount.divide(AMOUNT_PER_POINT, 0, RoundingMode.DOWN).intValue() * tier.getEarnMultiplier();
    }
}
