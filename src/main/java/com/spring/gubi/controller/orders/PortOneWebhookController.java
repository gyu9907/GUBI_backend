package com.spring.gubi.controller.orders;

import com.spring.gubi.application.payment.PaymentWebhookFacade;
import com.spring.gubi.dto.portone.PortOneWebhookRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Slf4j
@RequiredArgsConstructor
public class PortOneWebhookController {

    private final PaymentWebhookFacade paymentWebhookFacade;

    @PostMapping("/api/portone-webhook")
    public ResponseEntity<Map<String, String>> portoneWebhook(@RequestBody PortOneWebhookRequest request) {
        paymentWebhookFacade.updateOrderPayment(request);

        return ResponseEntity.ok().body(Map.of("message", "처리되었습니다."));
    }
}
