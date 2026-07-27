package az.edu.idtech.msnotification.controller;

import az.edu.idtech.msnotification.model.dto.response.NotificationResponse;
import az.edu.idtech.msnotification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Read the notifications generated from order events")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final NotificationService notificationService;

    @Operation(summary = "List the current user's notifications, newest first")
    @GetMapping("/my")
    @ResponseStatus(OK)
    public List<NotificationResponse> getMyNotifications(Authentication authentication) {
        return notificationService.getMyNotifications(authentication.getName());
    }

    @Operation(summary = "List every notification raised for an order (admin only)")
    @GetMapping("/orders/{orderId}")
    @ResponseStatus(OK)
    @PreAuthorize("hasRole('ADMIN')")
    public List<NotificationResponse> getByOrderId(@PathVariable Long orderId) {
        return notificationService.getByOrderId(orderId);
    }

    @Operation(summary = "Mark one of the current user's notifications as read")
    @PatchMapping("/{id}/read")
    @ResponseStatus(OK)
    public NotificationResponse markAsRead(@PathVariable Long id, Authentication authentication) {
        return notificationService.markAsRead(id, authentication.getName(), isAdmin(authentication));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ROLE_ADMIN::equals);
    }
}
