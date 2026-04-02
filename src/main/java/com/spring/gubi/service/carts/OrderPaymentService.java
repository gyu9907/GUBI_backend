package com.spring.gubi.service.carts;

import com.spring.gubi.dto.carts.CartReferenceDTO;
import com.spring.gubi.dto.payments.PaymentResultDTO;
import com.spring.gubi.dto.portone.PaymentAnnotationDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderPaymentService {
    private final PaymentService paymentService;
    private final OrderService orderService;
    private final CartService cartService;

    @Transactional
    public void completePaymentAndOrder(PaymentAnnotationDTO payment) {

        // 이미 처리된 웹훅인지 확인 (멱등성 체크)
        if(paymentService.isPaymentProcessed(payment)) {
            return;
        }

        // 결제 금액이 일치하는지 확인, 결제한 정보로 수정
        PaymentResultDTO result = paymentService.processPayment(payment);

        // 주문 정보 수정, 삭제할 장바구니 목록 반환
        List<CartReferenceDTO> cartRefs = orderService.updateOrderStatus(result);

        // 장바구니 삭제
        cartService.deleteByCartRefs(cartRefs);
    }
}
