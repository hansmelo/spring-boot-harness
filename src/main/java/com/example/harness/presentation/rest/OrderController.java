package com.example.harness.presentation.rest;

import com.example.harness.application.OrderUseCase;
import com.example.harness.domain.model.Order;
import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderUseCase orderUseCase;

    public OrderController(OrderUseCase orderUseCase) {
        this.orderUseCase = orderUseCase;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request, Principal principal) {
        Order created = orderUseCase.createOrder(principal.getName(), request.totalAmount());
        URI location = URI.create("/api/v1/orders/" + created.id());
        return ResponseEntity.created(location).body(OrderResponse.fromDomain(created));
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable UUID orderId, Principal principal) {
        return OrderResponse.fromDomain(
                orderUseCase.getOrderForCustomer(orderId, principal.getName()));
    }

    @PostMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(@PathVariable UUID orderId, Principal principal) {
        return OrderResponse.fromDomain(orderUseCase.cancelOrder(orderId, principal.getName()));
    }
}
