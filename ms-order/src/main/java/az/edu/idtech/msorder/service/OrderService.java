package az.edu.idtech.msorder.service;

import az.edu.idtech.msorder.client.CourierGateway;
import az.edu.idtech.msorder.config.PricingProperties;
import az.edu.idtech.msorder.exception.ConflictException;
import az.edu.idtech.msorder.exception.ResourceNotFoundException;
import az.edu.idtech.msorder.mapper.OrderMapper;
import az.edu.idtech.msorder.messaging.OutboxRecorder;
import az.edu.idtech.msorder.model.dto.external.CourierDto;
import az.edu.idtech.msorder.model.dto.request.CreateOrderRequest;
import az.edu.idtech.msorder.model.dto.response.OrderResponse;
import az.edu.idtech.msorder.model.entity.OrderEntity;
import az.edu.idtech.msorder.model.enumeration.OrderStatus;
import az.edu.idtech.msorder.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static az.edu.idtech.msorder.exception.ExceptionMessages.ILLEGAL_TRANSITION;
import static az.edu.idtech.msorder.exception.ExceptionMessages.ORDER_NOT_FOUND;
import static az.edu.idtech.msorder.exception.ExceptionMessages.ORDER_NOT_OWNED;
import static az.edu.idtech.msorder.messaging.RabbitMqConfig.RK_ORDER_ASSIGNED;
import static az.edu.idtech.msorder.messaging.RabbitMqConfig.RK_ORDER_CREATED;
import static az.edu.idtech.msorder.messaging.RabbitMqConfig.RK_ORDER_DELIVERED;
import static az.edu.idtech.msorder.messaging.RabbitMqConfig.RK_ORDER_PICKED_UP;
import static az.edu.idtech.msorder.messaging.RabbitMqConfig.RK_ORDER_REJECTED;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.ASSIGNED;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.CREATED;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.DELIVERED;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.PICKED_UP;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.REJECTED;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final String EVENT_ORDER_CREATED = "ORDER_CREATED";
    private static final String EVENT_ORDER_ASSIGNED = "ORDER_ASSIGNED";
    private static final String EVENT_ORDER_PICKED_UP = "ORDER_PICKED_UP";
    private static final String EVENT_ORDER_DELIVERED = "ORDER_DELIVERED";
    private static final String EVENT_ORDER_REJECTED = "ORDER_REJECTED";

    private static final Set<OrderStatus> REJECTABLE = EnumSet.of(CREATED, ASSIGNED);

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OutboxRecorder outboxRecorder;
    private final CourierGateway courierGateway;
    private final PricingProperties pricingProperties;

    @Transactional
    public OrderResponse create(CreateOrderRequest request, String customerEmail) {
        OrderEntity order = OrderEntity.builder()
                .customerEmail(customerEmail)
                .pickupAddress(request.pickupAddress())
                .deliveryAddress(request.deliveryAddress())
                .distanceKm(request.distanceKm())
                .price(calculatePrice(request.distanceKm()))
                .status(CREATED)
                .build();

        orderRepository.save(order);
        outboxRecorder.record(EVENT_ORDER_CREATED, RK_ORDER_CREATED, order);
        log.info("Order {} created for {} at {}", order.getId(), customerEmail, order.getPrice());
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse assign(Long id) {
        OrderEntity order = fetchEntity(id);
        requireStatus(order, CREATED, ASSIGNED);

        CourierDto courier = courierGateway.claimAvailableCourier();
        order.setCourierId(courier.id());
        order.setStatus(ASSIGNED);

        outboxRecorder.record(EVENT_ORDER_ASSIGNED, RK_ORDER_ASSIGNED, order);
        log.info("Order {} assigned to courier {}", id, courier.id());
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse pickUp(Long id) {
        OrderEntity order = fetchEntity(id);
        requireStatus(order, ASSIGNED, PICKED_UP);
        order.setStatus(PICKED_UP);

        outboxRecorder.record(EVENT_ORDER_PICKED_UP, RK_ORDER_PICKED_UP, order);
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse deliver(Long id) {
        OrderEntity order = fetchEntity(id);
        requireStatus(order, PICKED_UP, DELIVERED);
        order.setStatus(DELIVERED);

        outboxRecorder.record(EVENT_ORDER_DELIVERED, RK_ORDER_DELIVERED, order);
        log.info("Order {} delivered by courier {}", id, order.getCourierId());
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse reject(Long id) {
        OrderEntity order = fetchEntity(id);
        if (!REJECTABLE.contains(order.getStatus())) {
            throw new ConflictException(ILLEGAL_TRANSITION.formatted(order.getStatus(), REJECTED));
        }
        order.setStatus(REJECTED);

        outboxRecorder.record(EVENT_ORDER_REJECTED, RK_ORDER_REJECTED, order);
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id, String requesterEmail, boolean privileged) {
        OrderEntity order = fetchEntity(id);
        if (!privileged && !order.getCustomerEmail().equals(requesterEmail)) {
            throw new AccessDeniedException(ORDER_NOT_OWNED.formatted(id));
        }
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String customerEmail) {
        return orderRepository.findByCustomerEmailOrderByIdDesc(customerEmail).stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAll(Pageable pageable) {
        return orderRepository.findAll(pageable).map(orderMapper::toResponse);
    }

    private BigDecimal calculatePrice(BigDecimal distanceKm) {
        return pricingProperties.baseFee()
                .add(pricingProperties.perKm().multiply(distanceKm))
                .max(pricingProperties.minPrice())
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void requireStatus(OrderEntity order, OrderStatus required, OrderStatus target) {
        if (order.getStatus() != required) {
            throw new ConflictException(ILLEGAL_TRANSITION.formatted(order.getStatus(), target));
        }
    }

    private OrderEntity fetchEntity(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ORDER_NOT_FOUND.formatted(id)));
    }
}
