package com.harmoni.pos.customer.adapter.out.persistence.mybatis.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerTransactionEntity {

    private Long id;
    private Integer orderId;
    private Long customerId;
    private Integer storeId;
    private BigDecimal totalAmount;
    private Instant paidAt;
    private String itemsJson;
    private Instant createdAt;
}
