package com.example.harness.presentation.rest;

import com.example.harness.domain.model.Order;
import com.example.harness.domain.model.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID id, String customerId, BigDecimal totalAmount, OrderStatus status, Instant createdAt) {

    public static OrderResponse fromDomain(Order order) {
        return new OrderResponse(
                order.id(),
                order.customerId(),
                order.totalAmount(),
                order.status(),
                order.createdAt());
    }
}
