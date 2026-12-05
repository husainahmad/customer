package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.harmoni.pos.customer.application.port.out.CustomerTransactionRepository;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.TransactionItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@MybatisTest
@Import({MyBatisCustomerTransactionRepository.class, ObjectMapper.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:customer_transaction_repo_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MyBatisCustomerTransactionRepositoryTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private CustomerTransactionRepository repository;

    @BeforeAll
    void initSchema() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new EncodedResource(
                    new ClassPathResource("sql/schema-test.sql"), StandardCharsets.UTF_8));
        }
    }

    @Test
    void save_assignsIdAndRoundTripsItems() {
        CustomerTransaction transaction = CustomerTransaction.newTransaction(
                88, 7L, 2, new BigDecimal("30.00"), Instant.parse("2026-11-21T04:00:00Z"),
                List.of(new TransactionItem(3, 1, new BigDecimal("30.00"), BigDecimal.ZERO)));

        CustomerTransaction saved = repository.save(transaction);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getItems()).hasSize(1);
        assertThat(saved.getItems().get(0).productId()).isEqualTo(3);

        assertThat(repository.findByOrderId(88)).isPresent();
    }

    @Test
    void findByCustomerId_returnsOnlyThatCustomersTransactionsNewestFirst() {
        CustomerTransaction first = repository.save(CustomerTransaction.newTransaction(
                90, 7L, 2, new BigDecimal("10.00"), Instant.parse("2026-11-20T04:00:00Z"), List.of()));
        CustomerTransaction second = repository.save(CustomerTransaction.newTransaction(
                91, 7L, 2, new BigDecimal("20.00"), Instant.parse("2026-11-21T04:00:00Z"), List.of()));
        repository.save(CustomerTransaction.newTransaction(
                92, 8L, 2, new BigDecimal("30.00"), Instant.parse("2026-11-22T04:00:00Z"), List.of()));

        List<CustomerTransaction> history = repository.findByCustomerId(7L, null, 10);

        assertThat(history).extracting(CustomerTransaction::getOrderId).containsExactly(91, 90);

        List<CustomerTransaction> nextPage = repository.findByCustomerId(7L, second.getId(), 10);
        assertThat(nextPage).extracting(CustomerTransaction::getOrderId)
                .containsExactly(first.getOrderId());
    }

    @Test
    void save_sameOrderId_twice_violatesUniqueConstraint() {
        CustomerTransaction transaction = CustomerTransaction.newTransaction(
                89, null, 2, BigDecimal.ONE, Instant.now(), List.of());
        repository.save(transaction);

        CustomerTransaction duplicate = CustomerTransaction.newTransaction(
                89, null, 2, BigDecimal.TEN, Instant.now(), List.of());

        assertThatThrownBy(() -> repository.save(duplicate)).isInstanceOf(DuplicateKeyException.class);
    }
}
