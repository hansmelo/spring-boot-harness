package com.example.harness.presentation.rest;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CreateOrderRequest(
        @NotNull(message = "totalAmount is required")
                @Positive(message = "totalAmount must be greater than zero")
                @DecimalMax(
                        value = "1000000.00",
                        message = "totalAmount exceeds single-order limit")
                BigDecimal totalAmount) {}
