package by.baraznov.paymentservice.dto;

import by.baraznov.paymentservice.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentGetDTO(
        String id,
        Integer orderId,
        Integer userId,
        PaymentStatus status,
        LocalDateTime timestamp,
        BigDecimal paymentAmount
) {
}
