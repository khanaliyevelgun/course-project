package az.edu.idtech.mscourier.model.dto.request;

import az.edu.idtech.mscourier.model.enumeration.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateCourierRequest(

        @NotBlank(message = "fullName is required")
        String fullName,

        @NotBlank(message = "phone is required")
        @Pattern(regexp = "^\\+?[0-9]{7,20}$", message = "phone must be 7-20 digits, optional leading +")
        String phone,

        @NotNull(message = "vehicleType is required")
        VehicleType vehicleType,

        @NotNull(message = "userId is required")
        Long userId
) {
}
