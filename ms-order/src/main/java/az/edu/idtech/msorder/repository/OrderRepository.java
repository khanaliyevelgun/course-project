package az.edu.idtech.msorder.repository;

import az.edu.idtech.msorder.model.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByCustomerEmailOrderByIdDesc(String customerEmail);
}
