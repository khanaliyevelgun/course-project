package az.edu.idtech.mscourier.messaging.event;

public record OrderAssignedEvent(
        Long orderId,
        Long courierId
) {
}
