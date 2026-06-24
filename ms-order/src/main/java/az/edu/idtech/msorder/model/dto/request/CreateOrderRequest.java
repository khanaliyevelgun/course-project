package az.edu.idtech.msorder.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateOrderRequest(

        @NotBlank(message = "pickupAddress is required")
        String pickupAddress,

        @NotBlank(message = "deliveryAddress is required")
        String deliveryAddress,

        @NotNull(message = "distanceKm is required")
        @Positive(message = "distanceKm must be greater than 0")
        BigDecimal distanceKm
) {
}
