package com.example.harness.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderDomainUnitTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-12-15T12:00:00Z");

    @Test
    void createNewOrderWithValidInvariantsSucceeds() {
        Order order = Order.createNew("customer-123", new BigDecimal("149.90"), FIXED_NOW);

        assertThat(order.id()).isNotNull();
        assertThat(order.customerId()).isEqualTo("customer-123");
        assertThat(order.totalAmount()).isEqualByComparingTo("149.90");
        assertThat(order.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.createdAt()).isEqualTo(FIXED_NOW);
    }

    @Test
    void cancelActiveOrderTransitionsToCancelled() {
        Order active = Order.createNew("customer-123", new BigDecimal("50.00"), FIXED_NOW);

        Order cancelled = active.cancel();

        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(cancelled.id()).isEqualTo(active.id());
    }

    @Test
    void cancellingAlreadyCancelledOrderThrowsDomainException() {
        Order cancelled =
                Order.createNew("customer-123", new BigDecimal("50.00"), FIXED_NOW).cancel();

        assertThatThrownBy(cancelled::cancel)
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("already cancelled");
    }

    @Test
    void constructorRejectsInvalidFields() {
        UUID id = UUID.randomUUID();

        assertThatThrownBy(
                        () ->
                                new Order(
                                        null,
                                        "customer-1",
                                        BigDecimal.TEN,
                                        OrderStatus.CREATED,
                                        FIXED_NOW))
                .isInstanceOf(DomainValidationException.class);

        assertThatThrownBy(
                        () -> new Order(id, null, BigDecimal.TEN, OrderStatus.CREATED, FIXED_NOW))
                .isInstanceOf(DomainValidationException.class);

        assertThatThrownBy(
                        () -> new Order(id, "   ", BigDecimal.TEN, OrderStatus.CREATED, FIXED_NOW))
                .isInstanceOf(DomainValidationException.class);

        assertThatThrownBy(() -> new Order(id, "customer-1", null, OrderStatus.CREATED, FIXED_NOW))
                .isInstanceOf(DomainValidationException.class);

        assertThatThrownBy(
                        () ->
                                new Order(
                                        id,
                                        "customer-1",
                                        BigDecimal.ZERO,
                                        OrderStatus.CREATED,
                                        FIXED_NOW))
                .isInstanceOf(DomainValidationException.class);
    }
}
