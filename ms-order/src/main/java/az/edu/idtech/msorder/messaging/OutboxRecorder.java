package az.edu.idtech.msorder.messaging;

import az.edu.idtech.msorder.messaging.event.OrderEvent;
import az.edu.idtech.msorder.model.entity.OutboxEventEntity;
import az.edu.idtech.msorder.model.entity.OrderEntity;
import az.edu.idtech.msorder.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

import static az.edu.idtech.msorder.model.enumeration.OutboxStatus.PENDING;

@Component
@RequiredArgsConstructor
public class OutboxRecorder {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public void record(String eventType, String routingKey, OrderEntity order) {
        OrderEvent event = OrderEvent.of(eventType, order);
        OutboxEventEntity entity = OutboxEventEntity.builder()
                .eventType(eventType)
                .routingKey(routingKey)
                .payload(serialize(event))
                .status(PENDING)
                .createdAt(Instant.now())
                .build();
        outboxEventRepository.save(entity);
    }

    private String serialize(OrderEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize outbox payload for order " + event.orderId(), e);
        }
    }
}
