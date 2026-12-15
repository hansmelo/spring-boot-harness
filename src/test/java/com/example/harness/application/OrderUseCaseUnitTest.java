package com.example.harness.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.harness.domain.model.Order;
import com.example.harness.domain.model.OrderStatus;
import com.example.harness.domain.port.OrderRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderUseCaseUnitTest {

    private static final Instant NOW = Instant.parse("2026-12-15T15:00:00Z");

    @Mock private OrderRepositoryPort orderRepository;

    private OrderUseCase orderUseCase;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneOffset.UTC);
        orderUseCase = new OrderUseCase(orderRepository, fixedClock);
    }

    @Test
    void createOrderPersistsAndReturnsCreatedOrder() {
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order created = orderUseCase.createOrder("alice", new BigDecimal("99.95"));

        assertThat(created.customerId()).isEqualTo("alice");
        assertThat(created.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(created.createdAt()).isEqualTo(NOW);
    }

    @Test
    void getOrderForCustomerScopesByCustomerId() {
        Order existing = Order.createNew("alice", new BigDecimal("25.00"), NOW);
        when(orderRepository.findByIdAndCustomerId(existing.id(), "alice"))
                .thenReturn(Optional.of(existing));

        Order found = orderUseCase.getOrderForCustomer(existing.id(), "alice");

        assertThat(found.id()).isEqualTo(existing.id());
    }

    @Test
    void getOrderForDifferentCustomerThrowsNotFoundPreventingIdor() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findByIdAndCustomerId(orderId, "mallory"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderUseCase.getOrderForCustomer(orderId, "mallory"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void cancelOrderUpdatesStatusToCancelled() {
        Order existing = Order.createNew("alice", new BigDecimal("75.00"), NOW);
        when(orderRepository.findByIdAndCustomerId(existing.id(), "alice"))
                .thenReturn(Optional.of(existing));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order cancelled = orderUseCase.cancelOrder(existing.id(), "alice");

        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancelMissingOrderThrowsNotFound() {
        UUID missingId = UUID.randomUUID();
        when(orderRepository.findByIdAndCustomerId(missingId, "alice"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderUseCase.cancelOrder(missingId, "alice"))
                .isInstanceOf(OrderNotFoundException.class);
    }
}
