package az.edu.idtech.msorder.model.dto.response;

import az.edu.idtech.msorder.model.enumeration.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
        Long id,
        String customerEmail,
        String pickupAddress,
        String deliveryAddress,
        BigDecimal distanceKm,
        BigDecimal price,
        Long courierId,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
