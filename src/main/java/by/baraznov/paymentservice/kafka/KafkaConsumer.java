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
        System.out.println("Received order: " + order);
        paymentService.create(order);
        processOrder(order);
    }

    private void processOrder(OrderKafkaDTO order) {
        System.out.println("Processing order ID: " + order.orderId());
        System.out.println("User ID: " + order.userId());
        System.out.println("Amount: " + order.paymentAmount());
    }

}
