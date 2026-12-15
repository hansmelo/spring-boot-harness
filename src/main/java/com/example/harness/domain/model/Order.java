package com.example.harness.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Pure Domain Entity: zero Spring, JPA, or Jackson dependencies. */
public final class Order {

    private final UUID id;
    private final String customerId;
    private final BigDecimal totalAmount;
    private final OrderStatus status;
    private final Instant createdAt;

    public Order(
            UUID id,
            String customerId,
            BigDecimal totalAmount,
            OrderStatus status,
            Instant createdAt) {
        if (id == null) {
            throw new DomainValidationException("Order id must not be null");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new DomainValidationException("Customer id must not be blank");
        }
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("Total amount must be strictly positive");
        }
        this.id = id;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.status = Objects.requireNonNull(status, "Order status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created timestamp must not be null");
    }

    public static Order createNew(String customerId, BigDecimal totalAmount, Instant now) {
        return new Order(UUID.randomUUID(), customerId, totalAmount, OrderStatus.CREATED, now);
    }

    public Order cancel() {
        if (this.status == OrderStatus.CANCELLED) {
            throw new DomainValidationException("Order is already cancelled");
        }
        return new Order(
                this.id, this.customerId, this.totalAmount, OrderStatus.CANCELLED, this.createdAt);
    }

    public UUID id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public BigDecimal totalAmount() {
        return totalAmount;
    }

    public OrderStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
