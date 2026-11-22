package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.out.LoyaltyAccountRepository;
import com.harmoni.pos.customer.application.port.out.LoyaltyTransactionRepository;
import com.harmoni.pos.customer.domain.exception.InvalidLoyaltyRedemptionException;
import com.harmoni.pos.customer.domain.exception.LoyaltyAccountNotFoundException;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.LoyaltyAccount;
import com.harmoni.pos.customer.domain.model.LoyaltyTransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoyaltyServiceTest {

    @Mock
    private LoyaltyAccountRepository accounts;

    @Mock
    private LoyaltyTransactionRepository transactions;

    @InjectMocks
    private LoyaltyService service;

    private static CustomerTransaction transaction(BigDecimal amount) {
        return new CustomerTransaction(1L, 41, 7L, 2, amount, Instant.now(), List.of(), Instant.now());
    }

    private static LoyaltyAccount account(long id, int balance, int lifetime) {
        return new LoyaltyAccount(id, 7L, balance, lifetime);
    }

    @Test
    void earnForOrder_createsAccountAndAwardsPoints() {
        when(transactions.existsByOrderIdAndType(41, LoyaltyTransactionType.EARN)).thenReturn(false);
        when(accounts.findByCustomerId(7L)).thenReturn(Optional.empty());
        when(accounts.save(any(LoyaltyAccount.class))).thenAnswer(invocation -> {
            LoyaltyAccount source = invocation.getArgument(0);
            return account(1L, source.getPointsBalance(), source.getLifetimePoints());
        });

        service.earnForOrder(transaction(new BigDecimal("2500")));

        ArgumentCaptor<LoyaltyAccount> captor = ArgumentCaptor.forClass(LoyaltyAccount.class);
        verify(accounts, times(2)).save(captor.capture());
        assertThat(captor.getAllValues().get(1).getPointsBalance()).isEqualTo(2);
        assertThat(captor.getAllValues().get(1).getLifetimePoints()).isEqualTo(2);
        verify(transactions).insert(argThat(saved -> saved.getType() == LoyaltyTransactionType.EARN
                && saved.getPoints() == 2 && saved.getOrderId() == 41));
    }

    @Test
    void earnForOrder_whenAlreadyEarned_doesNothing() {
        when(transactions.existsByOrderIdAndType(41, LoyaltyTransactionType.EARN)).thenReturn(true);

        service.earnForOrder(transaction(BigDecimal.TEN));

        verifyNoInteractions(accounts);
        verify(transactions, never()).insert(any());
    }

    @Test
    void earnForOrder_withNoCustomer_doesNothing() {
        service.earnForOrder(new CustomerTransaction(1L, 41, null, 2, BigDecimal.TEN,
                Instant.now(), List.of(), Instant.now()));

        verifyNoInteractions(accounts, transactions);
    }

    @Test
    void redeem_insufficientPoints_throws() {
        when(accounts.findByCustomerId(7L)).thenReturn(Optional.of(account(1L, 5, 100)));

        assertThatThrownBy(() -> service.redeem(7L, 10))
                .isInstanceOf(InvalidLoyaltyRedemptionException.class);
        verify(transactions, never()).insert(any());
    }

    @Test
    void redeem_success_savesAccountAndRecordsTransaction() {
        when(accounts.findByCustomerId(7L)).thenReturn(Optional.of(account(1L, 10, 100)));
        when(accounts.save(any(LoyaltyAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoyaltyAccount result = service.redeem(7L, 4);

        assertThat(result.getPointsBalance()).isEqualTo(6);
        verify(transactions).insert(argThat(saved -> saved.getType() == LoyaltyTransactionType.REDEEM
                && saved.getPoints() == 4 && saved.getOrderId() == null));
    }

    @Test
    void getAccount_whenMissing_throws() {
        when(accounts.findByCustomerId(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getAccount(7L))
                .isInstanceOf(LoyaltyAccountNotFoundException.class);
    }
}
