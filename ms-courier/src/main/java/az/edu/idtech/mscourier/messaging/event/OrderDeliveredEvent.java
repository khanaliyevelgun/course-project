package az.edu.idtech.mscourier.messaging.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderDeliveredEvent(
        Long orderId,
        Long courierId
) {
}
