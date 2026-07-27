package az.edu.idtech.msorder.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor authorizationForwardingInterceptor() {
        return template -> {
            if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
                return;
            }
            String header = attributes.getRequest().getHeader(AUTHORIZATION);
            if (header != null && !template.headers().containsKey(AUTHORIZATION)) {
                template.header(AUTHORIZATION, header);
            }
        };
    }
}
