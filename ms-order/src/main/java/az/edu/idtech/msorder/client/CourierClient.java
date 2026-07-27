package az.edu.idtech.msorder.client;

import az.edu.idtech.msorder.model.dto.external.CourierDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "courier-service", url = "${feign.courier-service.url}")
public interface CourierClient {

    @GetMapping("/api/v1/couriers/internal/available")
    CourierDto getAvailableCourier();
}
