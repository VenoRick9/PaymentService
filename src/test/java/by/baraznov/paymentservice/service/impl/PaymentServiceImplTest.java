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
import by.baraznov.paymentservice.util.JwtUtils;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentCreateDTOMapper paymentCreateDTOMapper;

    @Mock
    private PaymentGetDTOMapper paymentGetDTOMapper;

    @Mock
    private WebClient randomNumberClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private KafkaProducer kafkaProducer;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    void test_createPayment() {
        OrderKafkaDTO orderKafkaDTO = new OrderKafkaDTO(1, 123, new BigDecimal("100.50"));
        Payment payment = Payment.builder()
                .orderId(123)
                .userId(1)
                .paymentAmount(new BigDecimal("100.50"))
                .build();

        Payment savedPayment = Payment.builder()
                .id("payment-123")
                .orderId(123)
                .userId(1)
                .status(PaymentStatus.SUCCESS)
                .timestamp(LocalDateTime.now())
                .paymentAmount(new BigDecimal("100.50"))
                .build();

        PaymentGetDTO expectedDTO = new PaymentGetDTO(
                "payment-123", 123, 1, PaymentStatus.SUCCESS,
                savedPayment.getTimestamp(), new BigDecimal("100.50")
        );

        when(paymentCreateDTOMapper.toEntity(orderKafkaDTO)).thenReturn(payment);
        when(randomNumberClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("50"));
        when(paymentRepository.save(payment)).thenReturn(savedPayment);
        when(paymentGetDTOMapper.toDto(any(Payment.class))).thenReturn(expectedDTO);
        doNothing().when(kafkaProducer).sendCreatePayment(any(PaymentKafkaDTO.class));

        PaymentGetDTO result = paymentService.create(orderKafkaDTO);

        assertNotNull(result);
        assertEquals("payment-123", result.id());
        assertEquals(123, result.orderId());
        assertEquals(1, result.userId());
        assertEquals(PaymentStatus.SUCCESS, result.status());
        assertEquals(new BigDecimal("100.50"), result.paymentAmount());
        verify(paymentRepository).save(payment);
        verify(kafkaProducer).sendCreatePayment(any(PaymentKafkaDTO.class));
    }

    @Test
    void test_getByUserId() {
        Integer userId = 1;
        Payment payment1 = Payment.builder()
                .id("payment-1")
                .orderId(123)
                .userId(1)
                .status(PaymentStatus.SUCCESS)
                .timestamp(LocalDateTime.now())
                .paymentAmount(new BigDecimal("100.50"))
                .build();
        Payment payment2 = Payment.builder()
                .id("payment-2")
                .orderId(124)
                .userId(1)
                .status(PaymentStatus.FAILED)
                .timestamp(LocalDateTime.now())
                .paymentAmount(new BigDecimal("200.75"))
                .build();
        List<Payment> payments = List.of(payment1, payment2);
        PaymentGetDTO dto1 = new PaymentGetDTO(
                "payment-1", 123, 1, PaymentStatus.SUCCESS,
                payment1.getTimestamp(), new BigDecimal("100.50")
        );
        PaymentGetDTO dto2 = new PaymentGetDTO(
                "payment-2", 124, 1, PaymentStatus.FAILED,
                payment2.getTimestamp(), new BigDecimal("200.75")
        );
        List<PaymentGetDTO> expectedDTOs = List.of(dto1, dto2);

        when(paymentRepository.findByUserId(userId)).thenReturn(payments);
        when(paymentGetDTOMapper.toDtos(payments)).thenReturn(expectedDTOs);

        List<PaymentGetDTO> result = paymentService.getByUserId(userId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("payment-1", result.get(0).id());
        assertEquals("payment-2", result.get(1).id());
        verify(paymentRepository).findByUserId(userId);
    }

    @Test
    void test_getByOrderId() {
        Integer orderId = 123;
        Payment payment = Payment.builder()
                .id("payment-123")
                .orderId(123)
                .userId(1)
                .status(PaymentStatus.SUCCESS)
                .timestamp(LocalDateTime.now())
                .paymentAmount(new BigDecimal("100.50"))
                .build();
        List<Payment> payments = List.of(payment);
        PaymentGetDTO expectedDTO = new PaymentGetDTO(
                "payment-123", 123, 1, PaymentStatus.SUCCESS,
                payment.getTimestamp(), new BigDecimal("100.50")
        );
        List<PaymentGetDTO> expectedDTOs = List.of(expectedDTO);

        when(paymentRepository.findByOrderId(orderId)).thenReturn(payments);
        when(paymentGetDTOMapper.toDtos(payments)).thenReturn(expectedDTOs);

        List<PaymentGetDTO> result = paymentService.getByOrderId(orderId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("payment-123", result.get(0).id());
        assertEquals(123, result.get(0).orderId());
        verify(paymentRepository).findByOrderId(orderId);
    }

    @Test
    void test_getByStatuses() {
        PaymentStatus status = PaymentStatus.SUCCESS;
        Payment payment1 = Payment.builder()
                .id("payment-1")
                .orderId(123)
                .userId(1)
                .status(PaymentStatus.SUCCESS)
                .timestamp(LocalDateTime.now())
                .paymentAmount(new BigDecimal("100.50"))
                .build();
        Payment payment2 = Payment.builder()
                .id("payment-2")
                .orderId(124)
                .userId(2)
                .status(PaymentStatus.SUCCESS)
                .timestamp(LocalDateTime.now())
                .paymentAmount(new BigDecimal("200.75"))
                .build();
        List<Payment> payments = List.of(payment1, payment2);
        PaymentGetDTO dto1 = new PaymentGetDTO(
                "payment-1", 123, 1, PaymentStatus.SUCCESS,
                payment1.getTimestamp(), new BigDecimal("100.50")
        );
        PaymentGetDTO dto2 = new PaymentGetDTO(
                "payment-2", 124, 2, PaymentStatus.SUCCESS,
                payment2.getTimestamp(), new BigDecimal("200.75")
        );
        List<PaymentGetDTO> expectedDTOs = List.of(dto1, dto2);

        when(paymentRepository.findByStatus(status)).thenReturn(payments);
        when(paymentGetDTOMapper.toDtos(payments)).thenReturn(expectedDTOs);

        List<PaymentGetDTO> result = paymentService.getByStatuses(status);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(PaymentStatus.SUCCESS, result.get(0).status());
        assertEquals(PaymentStatus.SUCCESS, result.get(1).status());
        verify(paymentRepository).findByStatus(status);
    }

    @Test
    void test_getTotalSumOfPaymentsForDatePeriod() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 31, 23, 59);
        String authToken = "Bearer token123";
        Payment payment1 = Payment.builder()
                .paymentAmount(new BigDecimal("100.50"))
                .build();
        Payment payment2 = Payment.builder()
                .paymentAmount(new BigDecimal("200.75"))
                .build();
        List<Payment> payments = List.of(payment1, payment2);
        Claims claims = mock(Claims.class);

        when(claims.getSubject()).thenReturn("1");
        when(jwtUtils.getAccessClaims("token123")).thenReturn(claims);
        when(paymentRepository.findByTimestampBetweenAndUserId(start, end, 1)).thenReturn(payments);

        Double result = paymentService.getTotalSumOfPaymentsForDatePeriod(start, end, authToken);

        assertNotNull(result);
        assertEquals(301.25, result, 0.001);
        verify(paymentRepository).findByTimestampBetweenAndUserId(start, end, 1);
        verify(jwtUtils).getAccessClaims("token123");
    }
}