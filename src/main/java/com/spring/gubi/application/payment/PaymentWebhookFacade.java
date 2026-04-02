package com.spring.gubi.application.payment;

import com.spring.gubi.dto.portone.PortOneWebhookRequest;
import com.spring.gubi.dto.portone.PaymentAnnotationDTO;
import com.spring.gubi.service.carts.OrderPaymentService;
import com.spring.gubi.service.carts.PaymentService;
import com.spring.gubi.service.carts.PortOneService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentWebhookFacade {
    private final PortOneService portOneService;
    private final OrderPaymentService orderPaymentService;

    public void updateOrderPayment(PortOneWebhookRequest request) {
        // PortOne 에서 결제 정보를 조회하기 위해 AccessToken 발급
        String accessToken = portOneService.getAccessToken();

        // impUid로 결제 정보 조회
        PaymentAnnotationDTO payment = portOneService.getPayment(accessToken, request.getImpUid());

        // merchantUid로 결제 조회, 결제 금액 검증, 결제 결과를 바탕으로 결제와 주문 정보 수정(트랜잭션 처리)
        orderPaymentService.completePaymentAndOrder(payment);
    }

}
