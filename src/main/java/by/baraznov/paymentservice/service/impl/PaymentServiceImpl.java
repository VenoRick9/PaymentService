package by.baraznov.paymentservice.service.impl;

import by.baraznov.paymentservice.dto.OrderKafkaDTO;
import by.baraznov.paymentservice.dto.PaymentGetDTO;
import by.baraznov.paymentservice.dto.PaymentKafkaDTO;
import by.baraznov.paymentservice.kafka.KafkaProducer;
import by.baraznov.paymentservice.mapper.PaymentCreateDTOMapper;
import by.baraznov.paymentservice.mapper.PaymentGetDTOMapper;
import by.baraznov.paymentservice.model.Payment;
import by.baraznov.paymentservice.model.PaymentStatus;
import by.baraznov.paymentservice.repository.PaymentRepository;
import by.baraznov.paymentservice.service.PaymentService;
import by.baraznov.paymentservice.util.DatePeriodException;
import by.baraznov.paymentservice.util.JwtUtils;
import by.baraznov.paymentservice.util.NumberServerException;
import io.jsonwebtoken.Claims;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;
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
    private final JwtUtils jwtUtils;
    private final KafkaProducer kafkaProducer;

    @Override
    @Transactional
    public PaymentGetDTO create(OrderKafkaDTO paymentCreateDTO) {
        Payment payment = paymentCreateDTOMapper.toEntity(paymentCreateDTO);
        Integer randomValue = getRandomNumber();
        setPaymentFields(randomValue, payment);
        paymentRepository.save(payment);
        kafkaProducer.sendCreatePayment(new PaymentKafkaDTO(payment.getId(), payment.getOrderId(),payment.getStatus().toString()));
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
    public Double getTotalSumOfPaymentsForDatePeriod(LocalDateTime start, LocalDateTime end,
                                                     String authentication) {
        Integer userId = getUserId(authentication);
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        if (end.isBefore(start)) {
            throw new DatePeriodException("End date cannot be earlier than start date");
        }
        List<Payment> test = paymentRepository.findByTimestampBetweenAndUserId(start, end,userId);
        BigDecimal total = test.stream()
                .map(Payment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.doubleValue();
    }


    private Integer getRandomNumber(){
        Mono<String> number = randomNumberClient
                .get()
                .uri("/integers/?num=1&min=1&max=100&col=1&base=10&format=plain&rnd=new")
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(3))
                .onErrorResume(ex -> {
                    throw new NumberServerException("Random number service error: " + ex.getMessage());
                });
        String numberString = number.block();
        if (numberString == null) {
            throw new NumberServerException("Random number service returned null");
        }
        return Integer.valueOf(numberString.trim());
    }
    private void setPaymentFields(Integer randomValue, Payment payment) {
        if (randomValue % 2 == 0) {
            payment.setStatus(PaymentStatus.SUCCESS);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }
        payment.setTimestamp(LocalDateTime.now());
    }
    private Integer getUserId(String authentication) {
        String token = authentication.startsWith("Bearer ") ?
                authentication.substring(7) : authentication;
        Claims claims = jwtUtils.getAccessClaims(token);
        return Integer.valueOf(claims.getSubject());
    }

}
