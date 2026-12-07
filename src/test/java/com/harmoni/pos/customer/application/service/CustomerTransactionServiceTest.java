package com.harmoni.pos.customer.application.service;

import com.harmoni.pos.customer.application.port.in.CustomerTransactionEventHandler;
import com.harmoni.pos.customer.application.port.in.CustomerTransactionPage;
import com.harmoni.pos.customer.application.port.in.CustomerTransactionResult;
import com.harmoni.pos.customer.application.port.in.RecordCustomerTransactionCommand;
import com.harmoni.pos.customer.application.port.out.CustomerTransactionRepository;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerTransactionServiceTest {

    @Mock
    private CustomerTransactionRepository repository;

    @Mock
    private CustomerTransactionEventHandler eventHandler;

    @Mock
    private LoyaltyRewardService loyaltyRewardService;

    @InjectMocks
    private CustomerTransactionService service;

    private static RecordCustomerTransactionCommand command() {
        return new RecordCustomerTransactionCommand(41, 7L, 2, new BigDecimal("25.00"),
                Instant.parse("2026-11-21T04:00:00Z"), List.of(), null, 1);
    }

    private static CustomerTransaction stored(long id) {
        return new CustomerTransaction(id, 41, 7L, 2, new BigDecimal("25.00"),
                Instant.parse("2026-11-21T04:00:00Z"), List.of(), Instant.now());
    }

    @Test
    void record_newTransaction_savesAndMarksCreated() {
        when(repository.findByOrderId(41)).thenReturn(Optional.empty());
        when(repository.save(any(CustomerTransaction.class))).thenReturn(stored(9L));

        CustomerTransactionResult result = service.record(command());

        assertThat(result.created()).isTrue();
        assertThat(result.transaction().getId()).isEqualTo(9L);
        verify(repository).save(any(CustomerTransaction.class));
        verify(eventHandler).handle(any(CustomerTransaction.class));
    }

    @Test
    void record_replay_returnsStoredTransactionWithoutSaving() {
        CustomerTransaction existing = stored(9L);
        when(repository.findByOrderId(41)).thenReturn(Optional.of(existing));

        CustomerTransactionResult result = service.record(command());

        assertThat(result.created()).isFalse();
        assertThat(result.transaction()).isEqualTo(existing);
        verify(repository, never()).save(any());
        verify(eventHandler, never()).handle(any());
    }

    @Test
    void history_returnsCursorPage() {
        List<CustomerTransaction> transactions = List.of(stored(9L));
        when(repository.findByCustomerId(7L, null, 21)).thenReturn(transactions);

        CustomerTransactionPage page = service.history(7L, null, null);

        assertThat(page.transactions()).isEqualTo(transactions);
        assertThat(page.hasMore()).isFalse();
        assertThat(page.nextCursor()).isNull();
    }

    @Test
    void record_concurrentDuplicate_returnsWinner() {
        CustomerTransaction winner = stored(10L);
        when(repository.findByOrderId(41)).thenReturn(Optional.empty(), Optional.of(winner));
        when(repository.save(any(CustomerTransaction.class))).thenThrow(new DuplicateKeyException("duplicate"));

        CustomerTransactionResult result = service.record(command());

        assertThat(result.created()).isFalse();
        assertThat(result.transaction()).isEqualTo(winner);
    }
}
