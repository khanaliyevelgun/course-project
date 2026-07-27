package az.edu.idtech.msnotification.service;

import az.edu.idtech.msnotification.exception.ResourceNotFoundException;
import az.edu.idtech.msnotification.mapper.NotificationMapper;
import az.edu.idtech.msnotification.messaging.event.OrderEvent;
import az.edu.idtech.msnotification.model.dto.response.NotificationResponse;
import az.edu.idtech.msnotification.model.entity.NotificationEntity;
import az.edu.idtech.msnotification.model.enumeration.NotificationType;
import az.edu.idtech.msnotification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static az.edu.idtech.msnotification.model.constants.ExceptionMessages.ACCESS_DENIED;
import static az.edu.idtech.msnotification.model.constants.ExceptionMessages.NOTIFICATION_NOT_FOUND;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Transactional
    public void handleOrderEvent(OrderEvent event) {
        Optional<NotificationType> type = resolveType(event.eventType());
        if (type.isEmpty()) {
            log.warn("Ignoring unknown event type {} for order {}", event.eventType(), event.orderId());
            return;
        }

        NotificationType notificationType = type.get();
        if (notificationRepository.existsByOrderIdAndType(event.orderId(), notificationType)) {
            log.info("Notification {} for order {} already exists, ignoring duplicate",
                    notificationType, event.orderId());
            return;
        }

        NotificationEntity notification = NotificationEntity.builder()
                .recipient(event.customerEmail())
                .type(notificationType)
                .orderId(event.orderId())
                .subject(buildSubject(notificationType, event))
                .body(buildBody(notificationType, event))
                .build();

        notificationRepository.save(notification);
        log.info("Notification {} for order {} delivered to {}",
                notificationType, event.orderId(), notification.getRecipient());
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(String recipient) {
        return notificationRepository.findByRecipientOrderByIdDesc(recipient).stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getByOrderId(Long orderId) {
        return notificationRepository.findByOrderIdOrderByIdAsc(orderId).stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markAsRead(Long id, String requester, boolean privileged) {
        NotificationEntity notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOTIFICATION_NOT_FOUND.formatted(id)));

        if (!privileged && !notification.getRecipient().equals(requester)) {
            throw new AccessDeniedException(ACCESS_DENIED);
        }

        notification.setIsRead(true);
        return notificationMapper.toResponse(notification);
    }

    private Optional<NotificationType> resolveType(String eventType) {
        if (eventType == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(NotificationType.valueOf(eventType));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private String buildSubject(NotificationType type, OrderEvent event) {
        return switch (type) {
            case ORDER_CREATED -> "Order #%d received".formatted(event.orderId());
            case ORDER_ASSIGNED -> "Order #%d has a courier".formatted(event.orderId());
            case ORDER_PICKED_UP -> "Order #%d is on its way".formatted(event.orderId());
            case ORDER_DELIVERED -> "Order #%d delivered".formatted(event.orderId());
            case ORDER_REJECTED -> "Order #%d cancelled".formatted(event.orderId());
        };
    }

    private String buildBody(NotificationType type, OrderEvent event) {
        return switch (type) {
            case ORDER_CREATED -> "We received your order from %s to %s. The total is %s."
                    .formatted(event.pickupAddress(), event.deliveryAddress(), event.price());
            case ORDER_ASSIGNED -> "Courier %d will collect your parcel from %s."
                    .formatted(event.courierId(), event.pickupAddress());
            case ORDER_PICKED_UP -> "Your parcel has been picked up and is heading to %s."
                    .formatted(event.deliveryAddress());
            case ORDER_DELIVERED -> "Your parcel was delivered to %s. Thank you for using our service."
                    .formatted(event.deliveryAddress());
            case ORDER_REJECTED -> "Your order was cancelled and you will not be charged.";
        };
    }
}
