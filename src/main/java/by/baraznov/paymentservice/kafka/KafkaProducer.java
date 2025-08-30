package by.baraznov.paymentservice.kafka;

import by.baraznov.paymentservice.dto.PaymentKafkaDTO;
import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class KafkaProducer {
    private final KafkaTemplate<String, PaymentKafkaDTO> template;
    private static final String TOPIC = "CREATE_PAYMENT";
    public void sendCreatePayment(PaymentKafkaDTO message) {
        this.template.send(TOPIC, message);
    }
}
