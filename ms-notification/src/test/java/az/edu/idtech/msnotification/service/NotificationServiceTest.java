package az.edu.idtech.msnotification.service;

import az.edu.idtech.msnotification.exception.ResourceNotFoundException;
import az.edu.idtech.msnotification.mapper.NotificationMapper;
import az.edu.idtech.msnotification.mapper.NotificationMapperImpl;
import az.edu.idtech.msnotification.messaging.event.OrderEvent;
import az.edu.idtech.msnotification.model.entity.NotificationEntity;
import az.edu.idtech.msnotification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static az.edu.idtech.msnotification.model.enumeration.NotificationType.ORDER_ASSIGNED;
import static az.edu.idtech.msnotification.model.enumeration.NotificationType.ORDER_CREATED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private static final String CUSTOMER = "customer@delivery.az";

    @Mock
    private NotificationRepository notificationRepository;

    private final NotificationMapper notificationMapper = new NotificationMapperImpl();

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(notificationRepository, notificationMapper);
    }

    @Test
    void anOrderCreatedEventBecomesACustomerNotification() {
        when(notificationRepository.existsByOrderIdAndType(42L, ORDER_CREATED)).thenReturn(false);

        notificationService.handleOrderEvent(event("ORDER_CREATED"));

        ArgumentCaptor<NotificationEntity> captor = ArgumentCaptor.forClass(NotificationEntity.class);
        verify(notificationRepository).save(captor.capture());
        NotificationEntity saved = captor.getValue();
        assertThat(saved.getRecipient()).isEqualTo(CUSTOMER);
        assertThat(saved.getType()).isEqualTo(ORDER_CREATED);
        assertThat(saved.getSubject()).contains("42");
        assertThat(saved.getBody()).contains("28 May").contains("Nizami 10").contains("13.30");
        assertThat(saved.getIsRead()).isFalse();
    }

    @Test
    void anOrderAssignedEventNamesTheCourier() {
        when(notificationRepository.existsByOrderIdAndType(42L, ORDER_ASSIGNED)).thenReturn(false);

        notificationService.handleOrderEvent(event("ORDER_ASSIGNED"));

        ArgumentCaptor<NotificationEntity> captor = ArgumentCaptor.forClass(NotificationEntity.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getBody()).contains("7");
    }

    @Test
    void anUnknownEventTypeIsIgnored() {
        notificationService.handleOrderEvent(event("ORDER_TELEPORTED"));

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void aRedeliveredEventDoesNotNotifyTwice() {
        when(notificationRepository.existsByOrderIdAndType(42L, ORDER_CREATED)).thenReturn(true);

        notificationService.handleOrderEvent(event("ORDER_CREATED"));

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void markingSomeoneElsesNotificationAsReadIsRefused() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification()));

        assertThatThrownBy(() -> notificationService.markAsRead(1L, "someone@else.az", false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void theOwnerCanMarkTheirNotificationAsRead() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification()));

        assertThat(notificationService.markAsRead(1L, CUSTOMER, false).isRead()).isTrue();
    }

    @Test
    void markingAnUnknownNotificationFails() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.markAsRead(99L, CUSTOMER, true))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private OrderEvent event(String eventType) {
        return new OrderEvent(eventType, 42L, CUSTOMER, 7L, new BigDecimal("13.30"), "28 May", "Nizami 10");
    }

    private NotificationEntity notification() {
        return NotificationEntity.builder()
                .id(1L)
                .recipient(CUSTOMER)
                .type(ORDER_CREATED)
                .orderId(42L)
                .subject("Order #42 received")
                .body("We received your order.")
                .build();
    }
}
