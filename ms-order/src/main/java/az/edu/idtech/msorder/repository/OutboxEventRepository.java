package az.edu.idtech.msorder.repository;

import az.edu.idtech.msorder.model.entity.OutboxEventEntity;
import az.edu.idtech.msorder.model.enumeration.OutboxStatus;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity, Long> {

    List<OutboxEventEntity> findByStatusOrderByIdAsc(OutboxStatus status, Limit limit);
}
