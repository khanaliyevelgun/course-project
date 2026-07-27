package az.edu.idtech.msorder.controller;

import az.edu.idtech.msorder.model.dto.request.CreateOrderRequest;
import az.edu.idtech.msorder.model.dto.response.OrderResponse;
import az.edu.idtech.msorder.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Create delivery orders and drive them through their lifecycle")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final OrderService orderService;

    @Operation(summary = "Place a new delivery order for the current user")
    @PostMapping
    @ResponseStatus(CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request, Authentication authentication) {
        return orderService.create(request, authentication.getName());
    }

    @Operation(summary = "List every order (admin only)")
    @GetMapping
    @ResponseStatus(OK)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<OrderResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return orderService.getAll(PageRequest.of(page, size));
    }

    @Operation(summary = "List the current user's own orders")
    @GetMapping("/my")
    @ResponseStatus(OK)
    public List<OrderResponse> getMyOrders(Authentication authentication) {
        return orderService.getMyOrders(authentication.getName());
    }

    @Operation(summary = "Get a single order, restricted to its owner unless the caller is an admin")
    @GetMapping("/{id}")
    @ResponseStatus(OK)
    public OrderResponse getById(@PathVariable Long id, Authentication authentication) {
        return orderService.getById(id, authentication.getName(), isAdmin(authentication));
    }

    @Operation(summary = "Assign the order to an available courier (admin only)")
    @PostMapping("/{id}/assign")
    @ResponseStatus(OK)
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse assign(@PathVariable Long id) {
        return orderService.assign(id);
    }

    @Operation(summary = "Mark the order as picked up by the courier")
    @PostMapping("/{id}/pickup")
    @ResponseStatus(OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'COURIER')")
    public OrderResponse pickUp(@PathVariable Long id) {
        return orderService.pickUp(id);
    }

    @Operation(summary = "Mark the order as delivered, which triggers courier payout")
    @PostMapping("/{id}/deliver")
    @ResponseStatus(OK)
    @PreAuthorize("hasAnyRole('ADMIN', 'COURIER')")
    public OrderResponse deliver(@PathVariable Long id) {
        return orderService.deliver(id);
    }

    @Operation(summary = "Reject an order that has not been picked up yet (admin only)")
    @PostMapping("/{id}/reject")
    @ResponseStatus(OK)
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse reject(@PathVariable Long id) {
        return orderService.reject(id);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ROLE_ADMIN::equals);
    }
}
