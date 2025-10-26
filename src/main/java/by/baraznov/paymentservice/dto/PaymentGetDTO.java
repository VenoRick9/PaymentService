package by.baraznov.paymentservice.dto;

import by.baraznov.paymentservice.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentGetDTO(
        String id,
        Integer orderId,
        UUID userId,
        PaymentStatus status,
        LocalDateTime timestamp,
        BigDecimal paymentAmount
) {
}
