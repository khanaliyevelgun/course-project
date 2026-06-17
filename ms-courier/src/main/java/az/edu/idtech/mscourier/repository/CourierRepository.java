package az.edu.idtech.mscourier.repository;

import az.edu.idtech.mscourier.model.entity.CourierEntity;
import az.edu.idtech.mscourier.model.enumeration.CourierStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface CourierRepository extends JpaRepository<CourierEntity, Long> {

    boolean existsByPhone(String phone);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CourierEntity> findFirstByStatusOrderByIdAsc(CourierStatus status);
}
