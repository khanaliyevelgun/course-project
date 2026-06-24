package az.edu.idtech.mspayment.model.dto.response;

import az.edu.idtech.mspayment.model.enumeration.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long orderId,
        Long courierId,
        BigDecimal amount,
        BigDecimal earning,
        PaymentStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
