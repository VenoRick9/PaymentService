package by.baraznov.paymentservice.config;

import by.baraznov.paymentservice.dto.PaymentKafkaDTO;
import by.baraznov.paymentservice.kafka.KafkaProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;

@Configuration
public class TestKafkaConfig {

    @Bean
    @Primary
    public KafkaProducer kafkaProducer() {
        KafkaProducer mock = mock(KafkaProducer.class);
        doNothing().when(mock).sendCreatePayment(any(PaymentKafkaDTO.class));
        return mock;
    }
}
