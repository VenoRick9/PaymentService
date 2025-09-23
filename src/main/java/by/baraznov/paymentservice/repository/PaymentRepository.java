package by.baraznov.paymentservice.repository;

import by.baraznov.paymentservice.model.Payment;
import by.baraznov.paymentservice.model.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {
    List<Payment> findByUserId(Integer userId);
    List<Payment> findByOrderId(Integer orderId);
    List<Payment> findByStatus(PaymentStatus status);

    List<Payment> findByTimestampBetweenAndUserId(LocalDateTime timestampAfter, LocalDateTime timestampBefore, Integer userId);
}
