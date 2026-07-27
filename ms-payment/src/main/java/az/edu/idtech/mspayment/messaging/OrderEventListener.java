package az.edu.idtech.mspayment.messaging;

import az.edu.idtech.mspayment.messaging.event.OrderDeliveredEvent;
import az.edu.idtech.mspayment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final PaymentService paymentService;

    @RabbitListener(queues = RabbitMqConfig.Q_ORDER_DELIVERED)
    public void onOrderDelivered(OrderDeliveredEvent event) {
        log.info("Received ORDER_DELIVERED for order {} -> courier {}", event.orderId(), event.courierId());
        paymentService.settleDeliveredOrder(event);
    }
}
