package az.edu.idtech.msorder.mapper;

import az.edu.idtech.msorder.model.dto.response.OrderResponse;
import az.edu.idtech.msorder.model.entity.OrderEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponse toResponse(OrderEntity entity);
}
