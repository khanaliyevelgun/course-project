package az.edu.idtech.msnotification.repository;

import az.edu.idtech.msnotification.model.entity.NotificationEntity;
import az.edu.idtech.msnotification.model.enumeration.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {

    List<NotificationEntity> findByRecipientOrderByIdDesc(String recipient);

    List<NotificationEntity> findByOrderIdOrderByIdAsc(Long orderId);

    boolean existsByOrderIdAndType(Long orderId, NotificationType type);
}
