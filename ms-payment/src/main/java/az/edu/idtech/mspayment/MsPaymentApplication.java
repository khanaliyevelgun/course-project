package az.edu.idtech.mspayment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan   // picks up JwtProperties (and PaymentProperties added in 3b)
public class MsPaymentApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsPaymentApplication.class, args);
    }
}
