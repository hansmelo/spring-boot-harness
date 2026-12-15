package com.example.harness.application;

import com.example.harness.domain.model.Order;
import com.example.harness.domain.port.OrderRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final Clock clock;

    public OrderUseCase(OrderRepositoryPort orderRepository, Clock clock) {
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    @Transactional
    public Order createOrder(String customerId, BigDecimal totalAmount) {
        Order order = Order.createNew(customerId, totalAmount, Instant.now(clock));
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrderForCustomer(UUID orderId, String customerId) {
        return orderRepository
                .findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Transactional
    public Order cancelOrder(UUID orderId, String customerId) {
        Order existing =
                orderRepository
                        .findByIdAndCustomerId(orderId, customerId)
                        .orElseThrow(() -> new OrderNotFoundException(orderId));
        return orderRepository.save(existing.cancel());
    }
}
