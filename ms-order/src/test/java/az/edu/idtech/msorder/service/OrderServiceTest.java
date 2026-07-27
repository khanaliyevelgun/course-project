package az.edu.idtech.msorder.service;

import az.edu.idtech.msorder.client.CourierGateway;
import az.edu.idtech.msorder.config.PricingProperties;
import az.edu.idtech.msorder.exception.ConflictException;
import az.edu.idtech.msorder.exception.ResourceNotFoundException;
import az.edu.idtech.msorder.mapper.OrderMapper;
import az.edu.idtech.msorder.mapper.OrderMapperImpl;
import az.edu.idtech.msorder.messaging.OutboxRecorder;
import az.edu.idtech.msorder.model.dto.external.CourierDto;
import az.edu.idtech.msorder.model.dto.request.CreateOrderRequest;
import az.edu.idtech.msorder.model.dto.response.OrderResponse;
import az.edu.idtech.msorder.model.entity.OrderEntity;
import az.edu.idtech.msorder.model.enumeration.OrderStatus;
import az.edu.idtech.msorder.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static az.edu.idtech.msorder.messaging.RabbitMqConfig.RK_ORDER_ASSIGNED;
import static az.edu.idtech.msorder.messaging.RabbitMqConfig.RK_ORDER_CREATED;
import static az.edu.idtech.msorder.messaging.RabbitMqConfig.RK_ORDER_DELIVERED;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.ASSIGNED;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.CREATED;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.DELIVERED;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.PICKED_UP;
import static az.edu.idtech.msorder.model.enumeration.OrderStatus.REJECTED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final String CUSTOMER = "customer@delivery.az";

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OutboxRecorder outboxRecorder;

    @Mock
    private CourierGateway courierGateway;

    private final OrderMapper orderMapper = new OrderMapperImpl();

    private final PricingProperties pricingProperties = new PricingProperties(
            new BigDecimal("2.50"), new BigDecimal("0.90"), new BigDecimal("3.00"));

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                orderRepository, orderMapper, outboxRecorder, courierGateway, pricingProperties);
    }

    @Test
    void createChargesBaseFeePlusDistance() {
        OrderResponse response = orderService.create(request("12.00"), CUSTOMER);

        assertThat(response.price()).isEqualByComparingTo("13.30");
        assertThat(response.status()).isEqualTo(CREATED);
        assertThat(response.customerEmail()).isEqualTo(CUSTOMER);
        verify(outboxRecorder).record(any(), eq(RK_ORDER_CREATED), any(OrderEntity.class));
    }

    @Test
    void createNeverChargesBelowMinimumPrice() {
        OrderResponse response = orderService.create(request("0.10"), CUSTOMER);

        assertThat(response.price()).isEqualByComparingTo("3.00");
    }

    @Test
    void assignClaimsCourierAndMovesOrderToAssigned() {
        OrderEntity order = order(CREATED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(courierGateway.claimAvailableCourier()).thenReturn(new CourierDto(7L, "Ali Aliyev", "FREE"));

        OrderResponse response = orderService.assign(1L);

        assertThat(response.status()).isEqualTo(ASSIGNED);
        assertThat(response.courierId()).isEqualTo(7L);
        verify(outboxRecorder).record(any(), eq(RK_ORDER_ASSIGNED), eq(order));
    }

    @Test
    void assignRejectsAnOrderThatIsAlreadyAssigned() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order(ASSIGNED)));

        assertThatThrownBy(() -> orderService.assign(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining(ASSIGNED.name());

        verify(courierGateway, never()).claimAvailableCourier();
        verify(outboxRecorder, never()).record(any(), any(), any());
    }

    @Test
    void deliverRequiresThePartToBePickedUpFirst() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order(ASSIGNED)));

        assertThatThrownBy(() -> orderService.deliver(1L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void deliverPublishesTheEventThatTriggersPayout() {
        OrderEntity order = order(PICKED_UP);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.deliver(1L);

        assertThat(response.status()).isEqualTo(DELIVERED);
        verify(outboxRecorder).record(any(), eq(RK_ORDER_DELIVERED), eq(order));
    }

    @Test
    void rejectIsOnlyAllowedBeforePickup() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order(CREATED)));
        assertThat(orderService.reject(1L).status()).isEqualTo(REJECTED);

        when(orderRepository.findById(2L)).thenReturn(Optional.of(order(DELIVERED)));
        assertThatThrownBy(() -> orderService.reject(2L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void getByIdHidesOrdersThatBelongToSomeoneElse() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order(CREATED)));

        assertThatThrownBy(() -> orderService.getById(1L, "someone@else.az", false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getByIdLetsAnAdminReadAnyOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order(CREATED)));

        assertThat(orderService.getById(1L, "admin@delivery.az", true).customerEmail()).isEqualTo(CUSTOMER);
    }

    @Test
    void getByIdFailsForAnUnknownOrder() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getById(99L, CUSTOMER, true))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createPersistsTheOrderBeforeRecordingTheEvent() {
        orderService.create(request("5.00"), CUSTOMER);

        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderRepository).save(captor.capture());
        assertThat(captor.getValue().getDistanceKm()).isEqualByComparingTo("5.00");
    }

    private CreateOrderRequest request(String distanceKm) {
        return new CreateOrderRequest("28 May", "Nizami 10", new BigDecimal(distanceKm));
    }

    private OrderEntity order(OrderStatus status) {
        return OrderEntity.builder()
                .id(1L)
                .customerEmail(CUSTOMER)
                .pickupAddress("28 May")
                .deliveryAddress("Nizami 10")
                .distanceKm(new BigDecimal("12.00"))
                .price(new BigDecimal("13.30"))
                .courierId(status == CREATED ? null : 7L)
                .status(status)
                .build();
    }
}
