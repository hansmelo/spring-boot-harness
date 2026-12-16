package com.example.harness.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.harness.domain.model.Order;
import com.example.harness.domain.model.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(JpaOrderRepositoryAdapter.class)
class JpaOrderRepositoryAdapterDataJpaTest {

    @Autowired private JpaOrderRepositoryAdapter adapter;

    @Test
    void saveAndUpdateOrderRespectsTenantScope() {
        Instant now = Instant.parse("2026-12-15T15:00:00Z");
        Order created = Order.createNew("alice", new BigDecimal("120.00"), now);

        Order saved = adapter.save(created);
        assertThat(saved.status()).isEqualTo(OrderStatus.CREATED);

        Order updated = adapter.save(saved.cancel());
        assertThat(updated.status()).isEqualTo(OrderStatus.CANCELLED);

        assertThat(adapter.findByIdAndCustomerId(saved.id(), "alice")).isPresent();
        assertThat(adapter.findByIdAndCustomerId(saved.id(), "other-tenant")).isEmpty();
    }
}
