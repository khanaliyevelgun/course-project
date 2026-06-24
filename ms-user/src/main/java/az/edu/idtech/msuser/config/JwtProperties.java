package az.edu.idtech.msuser.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "security.jwt")
@Validated
public record JwtProperties(
        String secret,
        TokenConfig accessToken,
        TokenConfig refreshToken
) {
    public record TokenConfig(long expiration) {}
}
