package az.edu.idtech.mscourier.service;

import az.edu.idtech.mscourier.exception.ConflictException;
import az.edu.idtech.mscourier.exception.ResourceNotFoundException;
import az.edu.idtech.mscourier.mapper.CourierMapper;
import az.edu.idtech.mscourier.model.dto.request.CreateCourierRequest;
import az.edu.idtech.mscourier.model.dto.response.CourierResponse;
import az.edu.idtech.mscourier.model.entity.CourierEntity;
import az.edu.idtech.mscourier.model.enumeration.CourierStatus;
import az.edu.idtech.mscourier.repository.CourierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static az.edu.idtech.mscourier.model.constants.ExceptionMessages.*;
import static az.edu.idtech.mscourier.model.enumeration.CourierStatus.BUSY;
import static az.edu.idtech.mscourier.model.enumeration.CourierStatus.FREE;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourierService {

    private final CourierRepository courierRepository;
    private final CourierMapper courierMapper;

    public CourierResponse create(CreateCourierRequest request) {
        if (courierRepository.existsByPhone(request.phone())) {
            throw new ConflictException(COURIER_PHONE_ALREADY_EXISTS.formatted(request.phone()));
        }
        CourierEntity entity = CourierEntity.builder()
                .fullName(request.fullName())
                .phone(request.phone())
                .vehicleType(request.vehicleType())
                .userId(request.userId())
                .status(FREE)
                .build();
        return courierMapper.toResponse(courierRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<CourierResponse> getAll(Pageable pageable) {
        return courierRepository.findAll(pageable)
                .map(courierMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CourierResponse getById(Long id) {
        return courierMapper.toResponse(fetchEntity(id));
    }

    @Transactional
    public CourierResponse updateStatus(Long id, CourierStatus status) {
        CourierEntity entity = fetchEntity(id);
        entity.setStatus(status);
        return courierMapper.toResponse(entity);
    }

    @Transactional
    public CourierResponse findAvailable() {
        CourierEntity courier = courierRepository.findFirstAvailable()
                .orElseThrow(() -> new ResourceNotFoundException(NO_AVAILABLE_COURIER));
        courier.setStatus(CourierStatus.BUSY);
        return courierMapper.toResponse(courier);
    }

    @Transactional
    public void markBusy(Long courierId) {
        courierRepository.findById(courierId).ifPresentOrElse(
                c -> {
                    c.setStatus(BUSY);
                    courierRepository.save(c);
                    log.info("Courier {} -> BUSY", courierId);
                },
                () -> log.warn("ORDER_ASSIGNED for courier {}", courierId));
    }

    @Transactional
    public void markFree(Long courierId) {
        courierRepository.findById(courierId).ifPresentOrElse(
                c -> {
                    c.setStatus(FREE);
                    courierRepository.save(c);
                    log.info("Courier {} -> FREE", courierId);
                },
                () -> log.warn("ORDER_DELIVERED referenced unknown courier {}", courierId));
    }

    private CourierEntity fetchEntity(Long id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(COURIER_NOT_FOUND.formatted(id)));
    }
}