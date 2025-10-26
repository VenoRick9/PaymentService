package by.baraznov.paymentservice.controller;

import by.baraznov.paymentservice.config.TestContainersConfig;
import by.baraznov.paymentservice.model.Payment;
import by.baraznov.paymentservice.model.PaymentStatus;
import by.baraznov.paymentservice.repository.PaymentRepository;
import by.baraznov.paymentservice.util.JwtUtilTest;
import by.baraznov.paymentservice.util.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtUtilTest jwtUtil;
    private String token;

    @Autowired
    private PaymentRepository paymentRepository;
    @MockBean
    private JwtUtils jwtUtils;
    private Payment payment1;
    private Payment payment2;
    private UUID userId1;
    private UUID userId2;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();

        userId1 = UUID.randomUUID();
        userId2 = UUID.randomUUID();

        payment1 = new Payment(null, 1, userId1, PaymentStatus.SUCCESS,
                LocalDateTime.now().minusDays(1), new BigDecimal("100.50"));

        payment2 = new Payment(null, 2, userId2, PaymentStatus.FAILED,
                LocalDateTime.now(), new BigDecimal("50.00"));

        paymentRepository.saveAll(List.of(payment1, payment2));
        token = jwtUtil.generateToken(payment1);
        Mockito.when(jwtUtils.getAccessClaims(Mockito.anyString()))
                .thenReturn(userId1);
    }

    @Test
    void test_getPaymentsByUserId() throws Exception {
        mockMvc.perform(get("/payments")
                        .param("userId", userId1.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentAmount").value(100.50));
    }

    @Test
    void test_getPaymentsByOrderId() throws Exception {
        mockMvc.perform(get("/payments")
                        .param("orderId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentAmount").value(50.00));
    }

    @Test
    void test_getPaymentsByStatus() throws Exception {
        mockMvc.perform(get("/payments")
                        .param("status", "FAILED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(userId2.toString()));
    }

    @Test
    void test_getTotalSumOfPaymentsForDatePeriod() throws Exception {
        LocalDate start = LocalDate.now().minusDays(2);
        LocalDate end = LocalDate.now().plusDays(1);

        mockMvc.perform(get("/payments")
                        .param("start", start.toString())
                        .param("end", end.toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("100.5"));
    }
}