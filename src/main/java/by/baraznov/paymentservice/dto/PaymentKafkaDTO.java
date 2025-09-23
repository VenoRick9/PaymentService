package by.baraznov.paymentservice.dto;

public record PaymentKafkaDTO(
        String id,
        Integer orderId,
        String status
) {
}
