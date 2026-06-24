package az.edu.idtech.mspayment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "payment")
public record PaymentProperties(
        BigDecimal earningRate
) {
}
