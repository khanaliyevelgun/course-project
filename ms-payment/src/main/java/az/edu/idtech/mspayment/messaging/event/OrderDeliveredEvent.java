package az.edu.idtech.mspayment.messaging.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderDeliveredEvent(
        Long orderId,
        Long courierId,
        BigDecimal price
) {
}
