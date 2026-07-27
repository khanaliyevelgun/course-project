package az.edu.idtech.msorder.client;

import az.edu.idtech.msorder.exception.ConflictException;
import az.edu.idtech.msorder.exception.ServiceUnavailableException;
import az.edu.idtech.msorder.model.dto.external.CourierDto;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static az.edu.idtech.msorder.exception.ExceptionMessages.COURIER_SERVICE_UNAVAILABLE;
import static az.edu.idtech.msorder.exception.ExceptionMessages.NO_AVAILABLE_COURIER;

@Slf4j
@Component
@RequiredArgsConstructor
public class CourierGateway {

    private final CourierClient courierClient;

    @Retry(name = "courier")
    @CircuitBreaker(name = "courier", fallbackMethod = "onFailure")
    public CourierDto claimAvailableCourier() {
        return courierClient.getAvailableCourier();
    }

    private CourierDto onFailure(FeignException.NotFound ex) {
        throw new ConflictException(NO_AVAILABLE_COURIER);
    }

    private CourierDto onFailure(Throwable throwable) {
        log.warn("Courier lookup failed: {}", throwable.getMessage());
        throw new ServiceUnavailableException(COURIER_SERVICE_UNAVAILABLE, throwable);
    }
}
