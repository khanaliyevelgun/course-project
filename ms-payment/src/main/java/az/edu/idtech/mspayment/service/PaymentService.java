package az.edu.idtech.mspayment.service;

import az.edu.idtech.mspayment.config.PaymentProperties;
import az.edu.idtech.mspayment.exception.ResourceNotFoundException;
import az.edu.idtech.mspayment.mapper.PaymentMapper;
import az.edu.idtech.mspayment.messaging.event.OrderDeliveredEvent;
import az.edu.idtech.mspayment.model.dto.response.CourierBalanceResponse;
import az.edu.idtech.mspayment.model.dto.response.PaymentResponse;
import az.edu.idtech.mspayment.model.entity.CourierBalanceEntity;
import az.edu.idtech.mspayment.model.entity.PaymentEntity;
import az.edu.idtech.mspayment.repository.CourierBalanceRepository;
import az.edu.idtech.mspayment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static az.edu.idtech.mspayment.exception.ExceptionMessages.BALANCE_NOT_FOUND;
import static az.edu.idtech.mspayment.exception.ExceptionMessages.PAYMENT_NOT_FOUND_FOR_ORDER;
import static az.edu.idtech.mspayment.model.enumeration.PaymentStatus.COMPLETED;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CourierBalanceRepository courierBalanceRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentProperties paymentProperties;

    @Transactional
    public void settleDeliveredOrder(OrderDeliveredEvent event) {
        if (paymentRepository.existsByOrderId(event.orderId())) {
            log.info("Order {} was already settled, ignoring duplicate event", event.orderId());
            return;
        }

        BigDecimal amount = event.price();
        BigDecimal earning = amount.multiply(paymentProperties.earningRate())
                .setScale(2, RoundingMode.HALF_UP);

        paymentRepository.save(PaymentEntity.builder()
                .orderId(event.orderId())
                .courierId(event.courierId())
                .amount(amount)
                .earning(earning)
                .status(COMPLETED)
                .build());

        creditCourier(event.courierId(), amount, earning);
        log.info("Order {} settled: amount {}, courier {} earned {}",
                event.orderId(), amount, event.courierId(), earning);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(paymentMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(PAYMENT_NOT_FOUND_FOR_ORDER.formatted(orderId)));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getByCourierId(Long courierId) {
        return paymentRepository.findByCourierIdOrderByIdDesc(courierId).stream()
                .map(paymentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourierBalanceResponse getBalance(Long courierId) {
        return courierBalanceRepository.findByCourierId(courierId)
                .map(paymentMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(BALANCE_NOT_FOUND.formatted(courierId)));
    }

    private void creditCourier(Long courierId, BigDecimal amount, BigDecimal earning) {
        CourierBalanceEntity balance = courierBalanceRepository.findWithLockByCourierId(courierId)
                .orElseGet(() -> courierBalanceRepository.save(CourierBalanceEntity.builder()
                        .courierId(courierId)
                        .build()));

        balance.setBalance(balance.getBalance().add(earning));
        balance.setTurnover(balance.getTurnover().add(amount));
        courierBalanceRepository.save(balance);
    }
}
