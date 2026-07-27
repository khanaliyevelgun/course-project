package az.edu.idtech.msnotification.messaging;

import az.edu.idtech.msnotification.messaging.event.OrderEvent;
import az.edu.idtech.msnotification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMqConfig.Q_ORDER_EVENTS)
    public void onOrderEvent(OrderEvent event) {
        log.info("Received {} for order {}", event.eventType(), event.orderId());
        notificationService.handleOrderEvent(event);
    }
}
