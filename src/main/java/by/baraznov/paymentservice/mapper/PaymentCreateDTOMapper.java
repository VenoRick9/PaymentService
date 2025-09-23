package by.baraznov.paymentservice.mapper;

import by.baraznov.paymentservice.dto.OrderKafkaDTO;
import by.baraznov.paymentservice.model.Payment;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapper.class)
public interface PaymentCreateDTOMapper extends BaseMapper<Payment, OrderKafkaDTO> {
}
