package com.example.harness.domain.port;

import com.example.harness.domain.model.Order;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepositoryPort {

    Order save(Order order);

    Optional<Order> findByIdAndCustomerId(UUID id, String customerId);
}
