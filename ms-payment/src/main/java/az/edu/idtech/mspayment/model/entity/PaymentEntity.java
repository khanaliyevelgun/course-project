package az.edu.idtech.mspayment.model.entity;

import az.edu.idtech.mspayment.model.enumeration.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "courier_id", nullable = false)
    private Long courierId;

    /** The delivery fee charged for the order (copied from the order's price). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    /** The courier's cut of the amount. Null until the order is delivered. */
    @Column(precision = 10, scale = 2)
    private BigDecimal earning;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;
}
