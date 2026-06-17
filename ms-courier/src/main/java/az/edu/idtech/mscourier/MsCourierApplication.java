package az.edu.idtech.mscourier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan   // picks up JwtProperties from security.jwt.*
public class MsCourierApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsCourierApplication.class, args);
    }
}
