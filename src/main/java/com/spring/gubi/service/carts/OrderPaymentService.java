package com.spring.gubi.service.carts;

import com.spring.gubi.dto.payments.PaymentResultDTO;
import com.spring.gubi.dto.portone.PaymentAnnotationDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderPaymentService {
    private final PaymentService paymentService;
    private final OrderService orderService;

    @Transactional
    public void completePaymentAndOrder(PaymentAnnotationDTO payment) {

        // 결제 금액이 일치하는지 확인, 결제한 정보로 수정
        PaymentResultDTO result = paymentService.processPayment(payment);

        // 주문 정보 수정
        orderService.updateOrderStatus(result);
    }
}
