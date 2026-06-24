package az.edu.idtech.mscourier.messaging.event;

public record OrderDeliveredEvent(
        Long orderId,
        Long courierId
) {
}
