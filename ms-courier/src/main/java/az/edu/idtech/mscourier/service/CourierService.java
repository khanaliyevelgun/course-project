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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourierService {

    private final CourierRepository courierRepository;
    private final CourierMapper courierMapper;

    @Transactional
    public CourierResponse create(CreateCourierRequest request) {
        if (courierRepository.existsByPhone(request.phone())) {
            throw new ConflictException("A courier with phone " + request.phone() + " already exists");
        }
        CourierEntity entity = CourierEntity.builder()
                .fullName(request.fullName())
                .phone(request.phone())
                .vehicleType(request.vehicleType())
                .userId(request.userId())
                .status(CourierStatus.FREE)
                .build();
        return courierMapper.toResponse(courierRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<CourierResponse> getAll() {
        return courierRepository.findAll().stream().map(courierMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CourierResponse getById(Long id) {
        return courierMapper.toResponse(getEntityOrThrow(id));
    }

    @Transactional
    public CourierResponse updateStatus(Long id, CourierStatus status) {
        CourierEntity entity = getEntityOrThrow(id);
        entity.setStatus(status);
        return courierMapper.toResponse(courierRepository.save(entity));
    }

    @Transactional
    public CourierResponse findAvailable() {
        CourierEntity courier = courierRepository.findFirstByStatusOrderByIdAsc(CourierStatus.FREE)
                .orElseThrow(() -> new ResourceNotFoundException("No available courier"));
        return courierMapper.toResponse(courier);
    }


    @Transactional
    public void markBusy(Long courierId) {
        courierRepository.findById(courierId).ifPresentOrElse(
                c -> {
                    c.setStatus(CourierStatus.BUSY);
                    courierRepository.save(c);
                    log.info("Courier {} -> BUSY", courierId);
                },
                () -> log.warn("ORDER_ASSIGNED for courier {}", courierId));
    }

    @Transactional
    public void markFree(Long courierId) {
        courierRepository.findById(courierId).ifPresentOrElse(
                c -> {
                    c.setStatus(CourierStatus.FREE);
                    courierRepository.save(c);
                    log.info("Courier {} -> FREE", courierId);
                },
                () -> log.warn("ORDER_DELIVERED referenced unknown courier {}", courierId));
    }

    private CourierEntity getEntityOrThrow(Long id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Courier not found: " + id));
    }
}
