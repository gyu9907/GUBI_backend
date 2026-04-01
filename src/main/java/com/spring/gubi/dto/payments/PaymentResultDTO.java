package com.spring.gubi.dto.payments;

import com.spring.gubi.domain.payments.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PaymentResultDTO {
    private PaymentStatus paymentStatus;
    private Long orderNo;
}
