package by.baraznov.paymentservice.service.impl;

import by.baraznov.paymentservice.dto.PaymentCreateDTO;
import by.baraznov.paymentservice.dto.PaymentGetDTO;
import by.baraznov.paymentservice.mapper.PaymentCreateDTOMapper;
import by.baraznov.paymentservice.mapper.PaymentGetDTOMapper;
import by.baraznov.paymentservice.model.Payment;
import by.baraznov.paymentservice.model.PaymentStatus;
import by.baraznov.paymentservice.repository.PaymentRepository;
import by.baraznov.paymentservice.service.PaymentService;
import by.baraznov.paymentservice.util.DatePeriodException;
import by.baraznov.paymentservice.util.NumberServerException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
@AllArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final PaymentCreateDTOMapper paymentCreateDTOMapper;
    private final PaymentGetDTOMapper paymentGetDTOMapper;
    private final WebClient randomNumberClient;

    @Override
    public PaymentGetDTO create(PaymentCreateDTO paymentCreateDTO) {
        Payment payment = paymentCreateDTOMapper.toEntity(paymentCreateDTO);
        Mono<Integer> number = randomNumberClient.
                get().
                uri("/api/v1.0/random").
                retrieve().
                bodyToMono(Integer.class);
        Integer randomValue = number.block();
        if (randomValue == null) {
            throw new NumberServerException("Random number service returned null");
        }
        if(randomValue % 2 == 0) {
            payment.setStatus(PaymentStatus.SUCCESS);
        }else{
            payment.setStatus(PaymentStatus.FAILED);
        }
        payment.setTimestamp(LocalDateTime.now());
        paymentRepository.save(payment);
        return paymentGetDTOMapper.toDto(payment);
    }

    @Override
    public List<PaymentGetDTO> getByUserId(Integer userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User id cannot be null");
        }
        return paymentGetDTOMapper.toDtos(paymentRepository.findByUserId(userId));
    }

    @Override
    public List<PaymentGetDTO> getByOrderId(Integer orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order id cannot be null");
        }
        return paymentGetDTOMapper.toDtos(paymentRepository.findByOrderId(orderId));
    }

    @Override
    public List<PaymentGetDTO> getByStatuses(PaymentStatus status) {
        return paymentGetDTOMapper.toDtos(paymentRepository.findByStatus(status));
    }

    @Override
    public Double getTotalSumOfPaymentsForDatePeriod(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        if (end.isBefore(start)) {
            throw new DatePeriodException("End date cannot be earlier than start date");
        }
        return paymentRepository.getTotalSumOfPaymentsForDatePeriod(start, end);
    }
}
