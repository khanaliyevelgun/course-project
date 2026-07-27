package az.edu.idtech.msnotification.mapper;

import az.edu.idtech.msnotification.model.dto.response.NotificationResponse;
import az.edu.idtech.msnotification.model.entity.NotificationEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    NotificationResponse toResponse(NotificationEntity entity);
}
