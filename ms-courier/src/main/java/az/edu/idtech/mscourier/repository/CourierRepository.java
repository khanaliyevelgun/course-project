package az.edu.idtech.mscourier.repository;

import az.edu.idtech.mscourier.model.entity.CourierEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CourierRepository extends JpaRepository<CourierEntity, Long> {

    boolean existsByPhone(String phone);

    Page<CourierEntity> findAllCouriers(Pageable pageable);

    // @Lock(PESSIMISTIC_WRITE)
    @Query(value = """
        SELECT * FROM couriers
        WHERE status = 'FREE'
        ORDER BY id ASC
        LIMIT 1
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    Optional<CourierEntity> findFirstAvailable();
}
