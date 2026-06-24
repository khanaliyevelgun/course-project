package az.edu.idtech.mspayment.mapper;

import az.edu.idtech.mspayment.model.dto.response.CourierBalanceResponse;
import az.edu.idtech.mspayment.model.dto.response.PaymentResponse;
import az.edu.idtech.mspayment.model.entity.CourierBalanceEntity;
import az.edu.idtech.mspayment.model.entity.PaymentEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    PaymentResponse toResponse(PaymentEntity entity);
    CourierBalanceResponse toResponse(CourierBalanceEntity entity);
}
