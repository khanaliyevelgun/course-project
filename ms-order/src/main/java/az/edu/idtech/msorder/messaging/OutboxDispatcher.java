package az.edu.idtech.msorder.messaging;

import az.edu.idtech.msorder.config.OutboxProperties;
import az.edu.idtech.msorder.model.entity.OutboxEventEntity;
import az.edu.idtech.msorder.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static az.edu.idtech.msorder.model.enumeration.OutboxStatus.PENDING;
import static az.edu.idtech.msorder.model.enumeration.OutboxStatus.SENT;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxDispatcher {

    private final OutboxEventRepository outboxEventRepository;
    private final OutboxProperties outboxProperties;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelayString = "${outbox.poll-interval-ms}")
    @Transactional
    public void dispatchPendingEvents() {
        List<OutboxEventEntity> pending =
                outboxEventRepository.findByStatusOrderByIdAsc(PENDING, Limit.of(outboxProperties.batchSize()));
        if (pending.isEmpty()) {
            return;
        }

        for (OutboxEventEntity event : pending) {
            try {
                rabbitTemplate.send(RabbitMqConfig.EXCHANGE, event.getRoutingKey(), toMessage(event));
                event.setStatus(SENT);
                event.setSentAt(Instant.now());
            } catch (Exception e) {
                log.error("Could not publish outbox event {} ({}), leaving it PENDING",
                        event.getId(), event.getRoutingKey(), e);
                throw e;
            }
        }
        outboxEventRepository.saveAll(pending);
        log.debug("Published {} outbox events", pending.size());
    }

    private Message toMessage(OutboxEventEntity event) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setContentEncoding(StandardCharsets.UTF_8.name());
        properties.setMessageId(String.valueOf(event.getId()));
        properties.setHeader("eventType", event.getEventType());
        return new Message(event.getPayload().getBytes(StandardCharsets.UTF_8), properties);
    }
}
