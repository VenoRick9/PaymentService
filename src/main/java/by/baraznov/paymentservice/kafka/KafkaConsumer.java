package by.baraznov.paymentservice.kafka;

import by.baraznov.paymentservice.dto.OrderKafkaDTO;
import by.baraznov.paymentservice.service.PaymentService;
import lombok.AllArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class KafkaConsumer {
    private final PaymentService paymentService;
    @KafkaListener(topics = "CREATE_ORDER", groupId = "group1", containerFactory = "kafkaListenerContainerFactory")
    public void listenCreateOrder(OrderKafkaDTO order) {
        paymentService.create(order);
    }
}
