package by.baraznov.paymentservice.mapper;

import by.baraznov.paymentservice.dto.PaymentGetDTO;
import by.baraznov.paymentservice.model.Payment;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapper.class)
public interface PaymentGetDTOMapper extends BaseMapper<Payment,PaymentGetDTO> {
}
