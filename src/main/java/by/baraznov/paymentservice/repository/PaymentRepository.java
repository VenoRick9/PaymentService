package by.baraznov.paymentservice.repository;

import by.baraznov.paymentservice.model.Payment;
import by.baraznov.paymentservice.model.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {
    Optional<Payment> findByUserId(Integer userId);
    Optional<Payment> findByOrderId(Integer orderId);
    Optional<Payment> findByStatusIn(List<PaymentStatus> status);
    Optional<Payment> findByTimestampBetween(LocalDateTime from, LocalDateTime to);
}
