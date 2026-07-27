package az.edu.idtech.msorder.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "outbox")
public record OutboxProperties(
        long pollIntervalMs,
        int batchSize
) {
}
