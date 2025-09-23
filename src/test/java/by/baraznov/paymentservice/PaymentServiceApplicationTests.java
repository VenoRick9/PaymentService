package by.baraznov.paymentservice;

import by.baraznov.paymentservice.config.TestContainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
@Import(TestContainersConfig.class)
class PaymentServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
