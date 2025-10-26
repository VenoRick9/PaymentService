package by.baraznov.paymentservice;

import by.baraznov.paymentservice.config.TestContainersConfig;
import by.baraznov.paymentservice.util.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
@Import(TestContainersConfig.class)
class PaymentServiceApplicationTests {
    @MockBean
    private JwtUtils jwtUtils;
    @Test
    void contextLoads() {
    }

}
