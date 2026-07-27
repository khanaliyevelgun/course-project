package az.edu.idtech.mscourier.model.dto.response;

import az.edu.idtech.mscourier.model.enumeration.CourierStatus;
import az.edu.idtech.mscourier.model.enumeration.VehicleType;

import java.time.Instant;

public record CourierResponse(
        Long id,
        String fullName,
        String phone,
        VehicleType vehicleType,
        CourierStatus status,
        Long userId,
        Instant createdAt,
        Instant updatedAt
) {
}
