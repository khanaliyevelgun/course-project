package az.edu.idtech.mspayment.repository;

import az.edu.idtech.mspayment.model.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {

    Optional<PaymentEntity> findByOrderId(Long orderId);   // used for idempotency + completion

    boolean existsByOrderId(Long orderId);

    List<PaymentEntity> findByCourierIdOrderByIdDesc(Long courierId);   // payment history
}
