package by.baraznov.paymentservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Document(collection = "payments")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Payment {
    @Id
    private String id;
    @Field("order_id")
    private Integer orderId;
    @Field("user_id")
    private UUID userId;
    private PaymentStatus status;
    private LocalDateTime timestamp;
    @Field("payment_amount")
    private BigDecimal paymentAmount;
}
