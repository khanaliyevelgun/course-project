package az.edu.idtech.msorder.messaging.event;

import az.edu.idtech.msorder.model.entity.OrderEntity;
import az.edu.idtech.msorder.model.enumeration.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderEvent(
        String eventType,
        Long orderId,
        String customerEmail,
        Long courierId,
        BigDecimal price,
        String pickupAddress,
        String deliveryAddress,
        OrderStatus status,
        Instant occurredAt
) {
    public static OrderEvent of(String eventType, OrderEntity order) {
        return new OrderEvent(
                eventType,
                order.getId(),
                order.getCustomerEmail(),
                order.getCourierId(),
                order.getPrice(),
                order.getPickupAddress(),
                order.getDeliveryAddress(),
                order.getStatus(),
                Instant.now());
    }
}
