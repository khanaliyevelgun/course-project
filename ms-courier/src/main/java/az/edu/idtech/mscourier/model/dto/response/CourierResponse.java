package az.edu.idtech.mscourier.model.dto.response;

import az.edu.idtech.mscourier.model.enumeration.CourierStatus;
import az.edu.idtech.mscourier.model.enumeration.VehicleType;

import java.time.LocalDateTime;

public record CourierResponse(
        String fullName,
        String phone,
        VehicleType vehicleType,
        CourierStatus status,
        Long userId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
