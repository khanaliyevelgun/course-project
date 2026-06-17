package az.edu.idtech.mscourier.mapper;

import az.edu.idtech.mscourier.model.dto.response.CourierResponse;
import az.edu.idtech.mscourier.model.entity.CourierEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CourierMapper {
    CourierResponse toResponse(CourierEntity entity);
}
