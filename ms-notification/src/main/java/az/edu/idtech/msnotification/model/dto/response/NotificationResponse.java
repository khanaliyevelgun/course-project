package az.edu.idtech.msnotification.model.dto.response;

import az.edu.idtech.msnotification.model.enumeration.NotificationType;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        String recipient,
        NotificationType type,
        Long orderId,
        String subject,
        String body,
        Boolean isRead,
        Instant createdAt
) {
}
