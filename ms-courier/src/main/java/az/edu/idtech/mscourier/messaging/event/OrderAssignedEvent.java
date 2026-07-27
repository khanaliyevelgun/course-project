package az.edu.idtech.mscourier.messaging.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderAssignedEvent(
        Long orderId,
        Long courierId
) {
}
