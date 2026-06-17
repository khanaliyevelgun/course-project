package az.edu.idtech.msuser.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        String secret,
        TokenConfig accessToken,
        TokenConfig refreshToken
) {
    public record TokenConfig(long expiration) {}
}
