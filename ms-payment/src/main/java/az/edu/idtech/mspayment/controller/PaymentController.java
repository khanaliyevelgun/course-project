package az.edu.idtech.mspayment.controller;

import az.edu.idtech.mspayment.model.dto.response.CourierBalanceResponse;
import az.edu.idtech.mspayment.model.dto.response.PaymentResponse;
import az.edu.idtech.mspayment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Courier payouts and balances recorded from delivered orders")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Get the payment recorded for an order")
    @GetMapping("/orders/{orderId}")
    @ResponseStatus(OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'COURIER')")
    public PaymentResponse getByOrderId(@PathVariable Long orderId) {
        return paymentService.getByOrderId(orderId);
    }

    @Operation(summary = "List every payment made to a courier")
    @GetMapping("/couriers/{courierId}")
    @ResponseStatus(OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'COURIER')")
    public List<PaymentResponse> getByCourierId(@PathVariable Long courierId) {
        return paymentService.getByCourierId(courierId);
    }

    @Operation(summary = "Get a courier's current balance and turnover")
    @GetMapping("/couriers/{courierId}/balance")
    @ResponseStatus(OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'COURIER')")
    public CourierBalanceResponse getBalance(@PathVariable Long courierId) {
        return paymentService.getBalance(courierId);
    }
}
