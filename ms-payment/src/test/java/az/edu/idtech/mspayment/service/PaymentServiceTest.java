package az.edu.idtech.mspayment.service;

import az.edu.idtech.mspayment.config.PaymentProperties;
import az.edu.idtech.mspayment.exception.ResourceNotFoundException;
import az.edu.idtech.mspayment.mapper.PaymentMapper;
import az.edu.idtech.mspayment.mapper.PaymentMapperImpl;
import az.edu.idtech.mspayment.messaging.event.OrderDeliveredEvent;
import az.edu.idtech.mspayment.model.entity.CourierBalanceEntity;
import az.edu.idtech.mspayment.model.entity.PaymentEntity;
import az.edu.idtech.mspayment.repository.CourierBalanceRepository;
import az.edu.idtech.mspayment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static az.edu.idtech.mspayment.model.enumeration.PaymentStatus.COMPLETED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final Long ORDER_ID = 42L;
    private static final Long COURIER_ID = 7L;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private CourierBalanceRepository courierBalanceRepository;

    private final PaymentMapper paymentMapper = new PaymentMapperImpl();

    private final PaymentProperties paymentProperties = new PaymentProperties(new BigDecimal("0.80"));

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(
                paymentRepository, courierBalanceRepository, paymentMapper, paymentProperties);
    }

    @Test
    void settlingAnOrderPaysTheCourierTheirShare() {
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        when(courierBalanceRepository.findWithLockByCourierId(COURIER_ID)).thenReturn(Optional.empty());
        when(courierBalanceRepository.save(any(CourierBalanceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        paymentService.settleDeliveredOrder(new OrderDeliveredEvent(ORDER_ID, COURIER_ID, new BigDecimal("13.30")));

        ArgumentCaptor<PaymentEntity> payment = ArgumentCaptor.forClass(PaymentEntity.class);
        verify(paymentRepository).save(payment.capture());
        assertThat(payment.getValue().getAmount()).isEqualByComparingTo("13.30");
        assertThat(payment.getValue().getEarning()).isEqualByComparingTo("10.64");
        assertThat(payment.getValue().getStatus()).isEqualTo(COMPLETED);
    }

    @Test
    void settlingAnOrderOpensABalanceForANewCourier() {
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        when(courierBalanceRepository.findWithLockByCourierId(COURIER_ID)).thenReturn(Optional.empty());
        when(courierBalanceRepository.save(any(CourierBalanceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        paymentService.settleDeliveredOrder(new OrderDeliveredEvent(ORDER_ID, COURIER_ID, new BigDecimal("10.00")));

        ArgumentCaptor<CourierBalanceEntity> balance = ArgumentCaptor.forClass(CourierBalanceEntity.class);
        verify(courierBalanceRepository, times(2)).save(balance.capture());
        assertThat(balance.getValue().getCourierId()).isEqualTo(COURIER_ID);
        assertThat(balance.getValue().getBalance()).isEqualByComparingTo("8.00");
        assertThat(balance.getValue().getTurnover()).isEqualByComparingTo("10.00");
    }

    @Test
    void settlingAnOrderTopsUpAnExistingBalance() {
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        when(courierBalanceRepository.findWithLockByCourierId(COURIER_ID)).thenReturn(Optional.of(
                CourierBalanceEntity.builder()
                        .courierId(COURIER_ID)
                        .balance(new BigDecimal("20.00"))
                        .turnover(new BigDecimal("25.00"))
                        .build()));

        paymentService.settleDeliveredOrder(new OrderDeliveredEvent(ORDER_ID, COURIER_ID, new BigDecimal("10.00")));

        ArgumentCaptor<CourierBalanceEntity> balance = ArgumentCaptor.forClass(CourierBalanceEntity.class);
        verify(courierBalanceRepository).save(balance.capture());
        assertThat(balance.getValue().getBalance()).isEqualByComparingTo("28.00");
        assertThat(balance.getValue().getTurnover()).isEqualByComparingTo("35.00");
    }

    @Test
    void aRedeliveredEventDoesNotPayTheCourierTwice() {
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(true);

        paymentService.settleDeliveredOrder(new OrderDeliveredEvent(ORDER_ID, COURIER_ID, new BigDecimal("13.30")));

        verify(paymentRepository, never()).save(any());
        verify(courierBalanceRepository, never()).save(any());
    }

    @Test
    void readingAPaymentForAnUnsettledOrderFails() {
        when(paymentRepository.findByOrderId(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.getByOrderId(ORDER_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(ORDER_ID.toString());
    }

    @Test
    void readingAMissingBalanceFails() {
        when(courierBalanceRepository.findByCourierId(COURIER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.getBalance(COURIER_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
