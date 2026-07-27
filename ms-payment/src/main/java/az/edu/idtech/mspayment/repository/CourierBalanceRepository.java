package az.edu.idtech.mspayment.repository;

import az.edu.idtech.mspayment.model.entity.CourierBalanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

public interface CourierBalanceRepository extends JpaRepository<CourierBalanceEntity, Long> {

    Optional<CourierBalanceEntity> findByCourierId(Long courierId);

    @Lock(PESSIMISTIC_WRITE)
    Optional<CourierBalanceEntity> findWithLockByCourierId(Long courierId);
}
