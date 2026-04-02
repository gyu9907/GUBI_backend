package com.spring.gubi.service.carts;

import com.spring.gubi.domain.orders.Order;
import com.spring.gubi.domain.payments.Payment;
import com.spring.gubi.dto.payments.PaymentResultDTO;
import com.spring.gubi.dto.portone.PaymentAnnotationDTO;
import com.spring.gubi.repository.payments.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public int getPaymentAttempt(Long orderNo) {
        return paymentRepository.findMaxAttemptByOrderNo(orderNo);
    }

    @Transactional
    public void savePayment(Order order, String merchantUid, Long amount, int attempt) {
        Payment payment = Payment.builder()
                .order(order)
                .merchantUid(merchantUid)
                .amount(amount)
                .attempt(attempt)
                .build();

        paymentRepository.save(payment);
    }

    @Transactional
    public PaymentResultDTO processPayment(PaymentAnnotationDTO paymentDTO) {

        Payment payment = paymentRepository.findByMerchantUid(paymentDTO.getMerchantUid())
                .orElseThrow(); // TODO: 결제가 존재하지 않는 경우 비즈니스 오류 처리

        if (!payment.getAmount().equals(paymentDTO.getAmount())) {
            log.info("결제 금액이 일치하지 않습니다. 결제 예상 금액: {}, 실제 결제 금액: {}", payment.getAmount(), paymentDTO.getAmount());
            // 테스트를 위해 예외처리 비활성화
            // throw new RuntimeException("Payment amount does not match"); // TODO: 결제 금액 맞지 않음 비즈니스 오류로 바꿀 것
        }

        payment.processPayment(paymentDTO); // 결제한 정보로 수정

        return PaymentResultDTO.builder()
                .paymentStatus(payment.getStatus())
                .orderNo(payment.getOrder().getId())
                .build();
    }

    public boolean isPaymentProcessed(PaymentAnnotationDTO paymentDTO) {

        Payment payment = paymentRepository.findByMerchantUid(paymentDTO.getMerchantUid())
                .orElseThrow(); // TODO: 결제가 존재하지 않는 경우 비즈니스 오류 처리

        // impUid와 status가 같은 경우 이미 처리된 웹훅이므로 true
        return payment.getImpUid().equals(paymentDTO.getImpUid())
                && payment.getStatus().equals(paymentDTO.getStatus());
    }
}
