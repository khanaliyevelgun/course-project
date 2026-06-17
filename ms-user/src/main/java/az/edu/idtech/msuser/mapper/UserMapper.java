package az.edu.idtech.msuser.mapper;

import az.edu.idtech.msuser.model.dto.response.UserResponse;
import az.edu.idtech.msuser.model.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(UserEntity user);
}
