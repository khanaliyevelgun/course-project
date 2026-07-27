package az.edu.idtech.msnotification.messaging.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderEvent(
        String eventType,
        Long orderId,
        String customerEmail,
        Long courierId,
        BigDecimal price,
        String pickupAddress,
        String deliveryAddress
) {
}
