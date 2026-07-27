package az.edu.idtech.mscourier.messaging;

import az.edu.idtech.mscourier.messaging.event.OrderAssignedEvent;
import az.edu.idtech.mscourier.messaging.event.OrderDeliveredEvent;
import az.edu.idtech.mscourier.messaging.event.OrderRejectedEvent;
import az.edu.idtech.mscourier.service.CourierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final CourierService courierService;

    @RabbitListener(queues = RabbitMqConfig.Q_ORDER_ASSIGNED)
    public void onOrderAssigned(OrderAssignedEvent event) {
        log.info("Received ORDER_ASSIGNED for order {} -> courier {}", event.orderId(), event.courierId());
        courierService.markBusy(event.courierId());
    }

    @RabbitListener(queues = RabbitMqConfig.Q_ORDER_DELIVERED)
    public void onOrderDelivered(OrderDeliveredEvent event) {
        log.info("Received ORDER_DELIVERED for order {} -> courier {}", event.orderId(), event.courierId());
        courierService.markFree(event.courierId());
    }

    @RabbitListener(queues = RabbitMqConfig.Q_ORDER_REJECTED)
    public void onOrderRejected(OrderRejectedEvent event) {
        if (event.courierId() == null) {
            log.info("Received ORDER_REJECTED for unassigned order {}", event.orderId());
            return;
        }
        log.info("Received ORDER_REJECTED for order {} -> courier {}", event.orderId(), event.courierId());
        courierService.markFree(event.courierId());
    }
}