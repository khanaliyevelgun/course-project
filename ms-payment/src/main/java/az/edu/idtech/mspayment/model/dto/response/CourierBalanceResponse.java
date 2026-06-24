package az.edu.idtech.mspayment.model.dto.response;

import java.math.BigDecimal;

public record CourierBalanceResponse(
        Long courierId,
        BigDecimal balance,
        BigDecimal turnover
) {
}
