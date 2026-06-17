package az.edu.idtech.mscourier.controller;

import az.edu.idtech.mscourier.model.dto.request.CreateCourierRequest;
import az.edu.idtech.mscourier.model.dto.request.UpdateCourierStatusRequest;
import az.edu.idtech.mscourier.model.dto.response.CourierResponse;
import az.edu.idtech.mscourier.service.CourierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/couriers")
@RequiredArgsConstructor
@Tag(name = "Couriers", description = "Manage couriers and their availability")
@SecurityRequirement(name = "bearerAuth")
public class CourierController {

    private final CourierService courierService;

    @Operation(summary = "Register a new courier (admin only)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CourierResponse create(@Valid @RequestBody CreateCourierRequest request) {
        return courierService.create(request);
    }

    @Operation(summary = "List all couriers")
    @GetMapping
    public List<CourierResponse> getAll() {
        return courierService.getAll();
    }

    @Operation(summary = "Get a single courier by id")
    @GetMapping("/{id}")
    public CourierResponse getById(@PathVariable Long id) {
        return courierService.getById(id);
    }

    @Operation(summary = "Override a courier's status, e.g. OFFLINE/FREE (admin only)")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public CourierResponse updateStatus(@PathVariable Long id,
                                        @Valid @RequestBody UpdateCourierStatusRequest request) {
        return courierService.updateStatus(id, request.status());
    }

    @Operation(summary = "Get one available (FREE) courier for assignment")
    @GetMapping("/internal/available")
    public CourierResponse getAvailable() {
        return courierService.findAvailable();
    }
}
