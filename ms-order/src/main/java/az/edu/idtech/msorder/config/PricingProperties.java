package az.edu.idtech.msorder.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "pricing")
public record PricingProperties(
        BigDecimal baseFee,
        BigDecimal perKm,
        BigDecimal minPrice
) {
}
