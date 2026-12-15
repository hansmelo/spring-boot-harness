package com.example.harness.infrastructure.persistence;

import com.example.harness.domain.model.Order;
import com.example.harness.domain.port.OrderRepositoryPort;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class JpaOrderRepositoryAdapter implements OrderRepositoryPort {

    private final SpringDataOrderJpaRepository jpaRepository;

    public JpaOrderRepositoryAdapter(SpringDataOrderJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity =
                jpaRepository
                        .findById(order.id())
                        .map(
                                existing -> {
                                    existing.setStatus(order.status());
                                    return existing;
                                })
                        .orElseGet(
                                () ->
                                        new OrderJpaEntity(
                                                order.id(),
                                                order.customerId(),
                                                order.totalAmount(),
                                                order.status(),
                                                order.createdAt()));
        OrderJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Order> findByIdAndCustomerId(UUID id, String customerId) {
        return jpaRepository.findByIdAndCustomerId(id, customerId).map(this::toDomain);
    }

    private Order toDomain(OrderJpaEntity entity) {
        return new Order(
                entity.getId(),
                entity.getCustomerId(),
                entity.getTotalAmount(),
                entity.getStatus(),
                entity.getCreatedAt());
    }
}
