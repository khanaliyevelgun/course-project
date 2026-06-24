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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/v1/couriers")
@RequiredArgsConstructor
@Tag(name = "Couriers", description = "Manage couriers and their availability")
@SecurityRequirement(name = "bearerAuth")
public class CourierController {

    private final CourierService courierService;

    @Operation(summary = "Register a new courier (admin only)")
    @PostMapping
    @ResponseStatus(CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CourierResponse create(@Valid @RequestBody CreateCourierRequest request) {
        return courierService.create(request);
    }

    @Operation(summary = "List all couriers")
    @GetMapping
    @ResponseStatus(OK)
    public Page<CourierResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return courierService.getAll(PageRequest.of(page, size));
    }

    @Operation(summary = "Get a single courier by id")
    @GetMapping("/{id}")
    @ResponseStatus(OK)
    public CourierResponse getById(@PathVariable Long id) {
        return courierService.getById(id);
    }

    @Operation(summary = "Override a courier's status, e.g. OFFLINE/FREE (admin only)")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(OK)
    public CourierResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateCourierStatusRequest request) {
        return courierService.updateStatus(id, request.status());
    }

    @Operation(summary = "Get one available (FREE) courier for assignment")
    @GetMapping("/internal/available")
    @ResponseStatus(OK)
    public CourierResponse getAvailable() {
        return courierService.findAvailable();
    }
}
