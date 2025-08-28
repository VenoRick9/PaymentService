package by.baraznov.paymentservice.service;

import by.baraznov.paymentservice.dto.PaymentCreateDTO;
import by.baraznov.paymentservice.dto.PaymentGetDTO;
import by.baraznov.paymentservice.model.PaymentStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentService {
    PaymentGetDTO create(PaymentCreateDTO paymentCreateDTO);
    List<PaymentGetDTO> getByUserId(Integer userId);
    List<PaymentGetDTO> getByOrderId(Integer orderId);
    List<PaymentGetDTO> getByStatuses(PaymentStatus status);
    Double getTotalSumOfPaymentsForDatePeriod(LocalDateTime start, LocalDateTime end,String authentication);
}
