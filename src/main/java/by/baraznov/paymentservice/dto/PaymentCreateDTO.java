package by.baraznov.paymentservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentCreateDTO(
        @NotNull(message = "Order id mustn't be null")
        @Positive(message = "Order id must be positive")
        Integer orderId,
        @NotNull(message = "User id mustn't be null")
        @Positive(message = "User id must be positive")
        Integer userId,
        @NotNull(message = "Payment amount mustn't be null")
        @DecimalMin(value = "0.00", message = "Payment amount must be positive or zero")
        BigDecimal paymentAmount
) {
}
