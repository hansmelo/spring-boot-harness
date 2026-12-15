package com.example.harness.presentation.rest;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.harness.application.OrderNotFoundException;
import com.example.harness.application.OrderUseCase;
import com.example.harness.domain.model.DomainValidationException;
import com.example.harness.domain.model.Order;
import com.example.harness.infrastructure.security.SecurityConfig;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class OrderControllerSliceTest {

    private static final Instant NOW = Instant.parse("2026-12-15T15:00:00Z");

    @Autowired private MockMvc mockMvc;

    @MockitoBean private OrderUseCase orderUseCase;

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/orders/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "alice")
    void createOrderWithValidPayloadReturns201() throws Exception {
        Order order = Order.createNew("alice", new BigDecimal("42.50"), NOW);
        when(orderUseCase.createOrder(eq("alice"), eq(new BigDecimal("42.50")))).thenReturn(order);

        mockMvc.perform(
                        post("/api/v1/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"totalAmount\": 42.50}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value("alice"))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    @WithMockUser(username = "alice")
    void createOrderWithNegativeAmountReturns400ProblemDetail() throws Exception {
        mockMvc.perform(
                        post("/api/v1/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"totalAmount\": -5.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Request Validation Failed"));
    }

    @Test
    @WithMockUser(username = "alice")
    void getMissingOrderReturns404ProblemDetail() throws Exception {
        UUID id = UUID.randomUUID();
        when(orderUseCase.getOrderForCustomer(id, "alice"))
                .thenThrow(new OrderNotFoundException(id));

        mockMvc.perform(get("/api/v1/orders/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Order Not Found"));
    }

    @Test
    @WithMockUser(username = "alice")
    void cancelAlreadyCancelledOrderReturns409ProblemDetail() throws Exception {
        UUID id = UUID.randomUUID();
        when(orderUseCase.cancelOrder(id, "alice"))
                .thenThrow(new DomainValidationException("Order is already cancelled"));

        mockMvc.perform(post("/api/v1/orders/" + id + "/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Domain Rule Violation"));
    }
}
