package az.edu.idtech.mscourier.model.dto.request;

import az.edu.idtech.mscourier.model.enumeration.CourierStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateCourierStatusRequest(
        @NotNull(message = "status is required")
        CourierStatus status
) {
}
