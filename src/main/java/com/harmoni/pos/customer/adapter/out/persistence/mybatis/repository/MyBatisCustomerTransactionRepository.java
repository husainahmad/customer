package com.harmoni.pos.customer.adapter.out.persistence.mybatis.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.CustomerTransactionMapper;
import com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity.CustomerTransactionEntity;
import com.harmoni.pos.customer.application.port.out.CustomerTransactionRepository;
import com.harmoni.pos.customer.domain.model.CustomerTransaction;
import com.harmoni.pos.customer.domain.model.TransactionItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MyBatisCustomerTransactionRepository implements CustomerTransactionRepository {

    private static final TypeReference<List<TransactionItem>> ITEM_LIST = new TypeReference<>() {
    };

    private final CustomerTransactionMapper mapper;
    private final ObjectMapper objectMapper;

    @Override
    public Optional<CustomerTransaction> findByOrderId(Integer orderId) {
        return mapper.findByOrderId(orderId).map(this::toDomain);
    }

    @Override
    public List<CustomerTransaction> findByCustomerId(long customerId, Long beforeId, int limit) {
        return mapper.findByCustomerId(customerId, beforeId, limit).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public CustomerTransaction save(CustomerTransaction transaction) {
        mapper.insert(toEntity(transaction));
        return mapper.findByOrderId(transaction.getOrderId())
                .map(this::toDomain)
                .orElseThrow(() -> new IllegalStateException(
                        "Transaction event not found after insert: order " + transaction.getOrderId()));
    }

    private CustomerTransactionEntity toEntity(CustomerTransaction transaction) {
        return CustomerTransactionEntity.builder()
                .orderId(transaction.getOrderId())
                .customerId(transaction.getCustomerId())
                .storeId(transaction.getStoreId())
                .totalAmount(transaction.getTotalAmount())
                .paidAt(transaction.getPaidAt())
                .itemsJson(toJson(transaction.getItems()))
                .build();
    }

    private CustomerTransaction toDomain(CustomerTransactionEntity entity) {
        return new CustomerTransaction(
                entity.getId(),
                entity.getOrderId(),
                entity.getCustomerId(),
                entity.getStoreId(),
                entity.getTotalAmount(),
                entity.getPaidAt(),
                fromJson(entity.getItemsJson()),
                entity.getCreatedAt());
    }

    private String toJson(List<TransactionItem> items) {
        try {
            return objectMapper.writeValueAsString(items);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize transaction items", e);
        }
    }

    private List<TransactionItem> fromJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, ITEM_LIST);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot deserialize transaction items", e);
        }
    }
}
