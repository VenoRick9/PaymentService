package by.baraznov.paymentservice;

import by.baraznov.paymentservice.config.TestContainersConfig;
import by.baraznov.paymentservice.config.TestKafkaConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
@Import({TestContainersConfig.class, TestKafkaConfig.class})
class PaymentServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
