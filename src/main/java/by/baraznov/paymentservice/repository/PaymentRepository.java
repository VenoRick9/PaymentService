package by.baraznov.paymentservice.repository;

import by.baraznov.paymentservice.model.Payment;
import by.baraznov.paymentservice.model.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {
    List<Payment> findByUserId(UUID userId);
    List<Payment> findByOrderId(Integer orderId);
    List<Payment> findByStatus(PaymentStatus status);

    List<Payment> findByTimestampBetweenAndUserId(LocalDateTime timestampAfter, LocalDateTime timestampBefore, UUID userId);
}
