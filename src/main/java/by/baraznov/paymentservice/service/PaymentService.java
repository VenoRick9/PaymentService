package by.baraznov.paymentservice.service;

import by.baraznov.paymentservice.dto.OrderKafkaDTO;
import by.baraznov.paymentservice.dto.PaymentGetDTO;
import by.baraznov.paymentservice.model.PaymentStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface PaymentService {
    PaymentGetDTO create(OrderKafkaDTO paymentCreateDTO);
    List<PaymentGetDTO> getByUserId(UUID userId);
    List<PaymentGetDTO> getByOrderId(Integer orderId);
    List<PaymentGetDTO> getByStatuses(PaymentStatus status);
    Double getTotalSumOfPaymentsForDatePeriod(LocalDateTime start, LocalDateTime end,String authentication);
}
